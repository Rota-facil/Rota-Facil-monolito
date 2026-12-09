package com.rota.facil.integration;

import com.rota.facil.Application;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@SpringBootTest(classes = Application.class)
@AutoConfigureMockMvc
@ActiveProfiles("integration")
@Execution(ExecutionMode.SAME_THREAD)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class RoutesTestcontainersIT extends BackendIntegrationSupport {
    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(
            DockerImageName.parse("postgis/postgis:16-3.4").asCompatibleSubstituteFor("postgres"))
            .withDatabaseName("rota_facil_integration")
            .withUsername("integration")
            .withPassword(UUID.randomUUID().toString());

    @Container
    static final GenericContainer<?> MINIO = new GenericContainer<>("pgsty/silo:RELEASE.2026-11-12T00-00-00Z")
            .withEnv("MINIO_ROOT_USER", "integration")
            .withEnv("MINIO_ROOT_PASSWORD", "integration-test-password")
            .withCommand("server /data")
            .withExposedPorts(9000)
            .waitingFor(Wait.forHttp("/minio/health/ready").forPort(9000))
            .withStartupTimeout(Duration.ofMinutes(2));

    private static final KeyPair JWT_KEYS = generateJwtKeys();

    @DynamicPropertySource
    static void configureTestProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("minio.url", () -> "http://" + MINIO.getHost() + ":" + MINIO.getMappedPort(9000));
        registry.add("minio.public.url", () -> "http://" + MINIO.getHost() + ":" + MINIO.getMappedPort(9000));
        registry.add("minio.access.key", () -> "integration");
        registry.add("minio.secret.key", () -> "integration-test-password");
        registry.add("minio.bucket.name", () -> "integration-tests");
        registry.add("security.public.key", () -> Base64.getEncoder().encodeToString(JWT_KEYS.getPublic().getEncoded()));
        registry.add("security.private.key", () -> Base64.getEncoder().encodeToString(JWT_KEYS.getPrivate().getEncoded()));
    }

    private static KeyPair generateJwtKeys() {
        try {
            var generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Não foi possível gerar as chaves RSA de teste", exception);
        }
    }

    @Test
    void loginIssuesPersistedTokenAcceptedByProtectedEndpoint() throws Exception {
        var tenant = tenant();

        mvc.perform(get("/users/me").header("Authorization", "Bearer " + tenant.admin().token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(tenant.admin().email()));

        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM user_token_tb", Integer.class));
    }

    @Test
    void loginRejectsIncorrectPassword() throws Exception {
        var tenant = tenant();
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", tenant.admin().email(), "password", "incorrect"))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anonymousUserCannotListOrCreateRoutes() throws Exception {
        mvc.perform(get("/routes")).andExpect(status().isUnauthorized());
        mvc.perform(post("/routes").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
        assertEquals(0, countRoutes());
    }

    @ParameterizedTest
    @ValueSource(strings = {"STUDENT", "DRIVER"})
    void nonAdminCannotCreateRoute(String role) throws Exception {
        var tenant = tenant();
        var resources = resources(tenant);
        var user = account(tenant.id(), role);
        mvc.perform(post("/routes").header("Authorization", "Bearer " + user.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(routeRequest(resources, "Rota proibida", List.of()))))
                .andExpect(status().isForbidden());
        assertEquals(0, countRoutes());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void createsRouteWithPersistedAssociationsAndTripsOnlyForSelectedDay(boolean runsToday) throws Exception {
        var tenant = tenant();
        var resources = resources(tenant);
        var days = runsToday ? List.of(LocalDate.now().getDayOfWeek().name()) : List.<String>of();

        var route = postJson("/routes", tenant.admin().token(), routeRequest(resources, "Rota integrada", days));
        var id = UUID.fromString(route.get("id").asString());

        assertEquals(tenant.id().toString(), route.get("prefectureId").asString());
        assertEquals(resources.vehicleId().toString(), route.get("vehicles").get(0).get("id").asString());
        assertEquals(resources.plate(), route.get("vehicles").get(0).get("plate").asString());
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM routes_tb WHERE route_id = ? AND prefecture_id = ?",
                Integer.class, id, tenant.id()));
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM route_recurring_tb WHERE route_id = ? AND vehicle_id = ?",
                Integer.class, id, resources.vehicleId()));
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM routes_institutions_tb WHERE route_id = ? AND institution_id = ?",
                Integer.class, id, resources.institutionId()));
        assertEquals(1, jdbc.queryForObject("SELECT count(*) FROM board_points_routes_tb WHERE route_id = ? AND board_point_id = ?",
                Integer.class, id, resources.pointId()));
        assertEquals(runsToday ? 1 : 0, jdbc.queryForObject("SELECT count(*) FROM trips_tb WHERE route_id = ?",
                Integer.class, id));

        mvc.perform(get("/routes/{id}", id).header("Authorization", "Bearer " + tenant.admin().token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Rota integrada"))
                .andExpect(jsonPath("$.vehicles[0].id").value(resources.vehicleId().toString()));
    }

    @Test
    void createsRouteWithoutVehiclesWithoutMapperNullPointer() throws Exception {
        var tenant = tenant();
        var body = new HashMap<>(routeRequest(resources(tenant), "Rota sem veículo", List.of()));
        body.put("vehicles", List.of());
        var route = postJson("/routes", tenant.admin().token(), body);

        assertEquals(0, route.get("vehicles").size());
        assertEquals(1, countRoutes());
        assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM route_recurring_tb", Integer.class));
    }

    @Test
    void rejectsMissingRouteNameWithoutPersistingRoute() throws Exception {
        var tenant = tenant();
        var body = new HashMap<>(routeRequest(resources(tenant), "Nome removido", List.of()));
        body.remove("name");
        mvc.perform(post("/routes").header("Authorization", "Bearer " + tenant.admin().token())
                        .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)))
                .andExpect(status().isBadRequest());
        assertEquals(0, countRoutes());
    }

    @Test
    void paginatesOnlyActiveRoutesFromAuthenticatedPrefecture() throws Exception {
        var first = tenant();
        var second = tenant();
        var resources = resources(first);
        for (String name : List.of("A1", "A2", "A3")) {
            postJson("/routes", first.admin().token(), routeRequest(resources, name, List.of()));
        }
        postJson("/routes", second.admin().token(), routeRequest(resources(second), "Outra prefeitura", List.of()));
        jdbc.update("UPDATE routes_tb SET active = false WHERE name = 'A3'");

        mvc.perform(get("/routes").param("page", "0").param("size", "1").param("sort", "name,asc")
                        .header("Authorization", "Bearer " + first.admin().token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].name").value("A1"))
                .andExpect(jsonPath("$.page.totalElements").value(2))
                .andExpect(jsonPath("$.page.totalPages").value(2));
        mvc.perform(get("/routes").param("page", "1").param("size", "1").param("sort", "name,asc")
                        .header("Authorization", "Bearer " + first.admin().token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].name").value("A2"));
    }

    @Test
    void cannotReadRouteFromAnotherPrefectureById() throws Exception {
        var owner = tenant();
        var other = tenant();
        var route = postJson("/routes", owner.admin().token(), routeRequest(resources(owner), "Rota privada", List.of()));

        mvc.perform(get("/routes/{id}", route.get("id").asString())
                        .header("Authorization", "Bearer " + other.admin().token()))
                .andExpect(status().isNotFound());
    }

    @Test
    void cannotDeactivateRouteFromAnotherPrefectureById() throws Exception {
        var owner = tenant();
        var other = tenant();
        var route = postJson("/routes", owner.admin().token(), routeRequest(resources(owner), "Rota privada", List.of()));
        var id = UUID.fromString(route.get("id").asString());

        mvc.perform(delete("/routes/{id}", id).header("Authorization", "Bearer " + other.admin().token()))
                .andExpect(status().isNotFound());
        assertEquals(true, jdbc.queryForObject("SELECT active FROM routes_tb WHERE route_id = ?", Boolean.class, id));
    }

    @Test
    void ownerDeactivationRemovesRecurrenceAndRouteFromListing() throws Exception {
        var tenant = tenant();
        var route = postJson("/routes", tenant.admin().token(), routeRequest(resources(tenant), "Rota desativada", List.of()));
        var id = UUID.fromString(route.get("id").asString());

        mvc.perform(delete("/routes/{id}", id).header("Authorization", "Bearer " + tenant.admin().token()))
                .andExpect(status().isOk());

        assertFalse(jdbc.queryForObject("SELECT active FROM routes_tb WHERE route_id = ?", Boolean.class, id));
        assertEquals(0, jdbc.queryForObject("SELECT count(*) FROM route_recurring_tb WHERE route_id = ?", Integer.class, id));
        mvc.perform(get("/routes").header("Authorization", "Bearer " + tenant.admin().token()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(0)));
    }

    private int countRoutes() {
        return jdbc.queryForObject("SELECT count(*) FROM routes_tb", Integer.class);
    }
}
