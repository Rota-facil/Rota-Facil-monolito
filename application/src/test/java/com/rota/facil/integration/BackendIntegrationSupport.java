package com.rota.facil.integration;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

abstract class BackendIntegrationSupport {
    @Autowired protected MockMvc mvc;
    @Autowired protected JdbcTemplate jdbc;
    @Autowired protected ObjectMapper json;
    @Autowired protected PasswordEncoder passwordEncoder;

    // Only SMTP is replaced. Security, use cases, mappers, repositories and storage are real.
    @MockitoBean JavaMailSender mailSender;

    @Autowired protected org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry listeners;
    @Autowired protected org.springframework.amqp.rabbit.core.RabbitAdmin rabbitAdmin;

    @BeforeEach
    void cleanDomainData() throws InterruptedException {
        var stopped = new java.util.concurrent.CountDownLatch(1);
        listeners.stop(stopped::countDown);
        org.junit.jupiter.api.Assertions.assertTrue(stopped.await(30, java.util.concurrent.TimeUnit.SECONDS));
        for (var subscription : com.rota.facil.messaging.config.RabbitQueues.subscriptions()) {
            rabbitAdmin.purgeQueue(subscription.queue());
            rabbitAdmin.purgeQueue(subscription.deadLetterQueue());
        }
        jdbc.execute("TRUNCATE TABLE prefectures_tb, routes_tb, audit_events, notifications_tb, consumed_messages_tb CASCADE");
        org.mockito.Mockito.when(mailSender.createMimeMessage()).thenAnswer(invocation ->
                new jakarta.mail.internet.MimeMessage(jakarta.mail.Session.getInstance(new java.util.Properties())));
        listeners.start();
    }

    protected Tenant tenant() throws Exception {
        var id = UUID.randomUUID();
        jdbc.update("INSERT INTO prefectures_tb (prefecture_id, name, region, uf) VALUES (?, ?, 'NORTH_EAST', 'CE')",
                id, "Prefeitura " + id.toString().substring(0, 8));
        return new Tenant(id, account(id, "ADMIN"));
    }

    protected Account account(UUID prefectureId, String role) throws Exception {
        var id = UUID.randomUUID();
        String email = id + "@example.test";
        String password = UUID.randomUUID().toString();
        jdbc.update("""
                INSERT INTO users_tb (user_id, prefecture_id, name, email, password, role)
                VALUES (?, ?, ?, ?, ?, ?)
                """, id, prefectureId, "Conta " + role, email, passwordEncoder.encode(password), role);
        var result = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk()).andReturn();
        String token = json.readTree(result.getResponse().getContentAsString()).get("accessToken").asString();
        return new Account(id, email, password, token);
    }

    protected JsonNode postJson(String path, String token, Object body) throws Exception {
        var result = mvc.perform(post(path).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)))
                .andExpect(status().isCreated()).andReturn();
        return json.readTree(result.getResponse().getContentAsString());
    }

    protected Resources resources(Tenant tenant) throws Exception {
        var driver = account(tenant.id(), "DRIVER");
        String plate = "IT" + UUID.randomUUID().toString().substring(0, 6);
        var vehicle = postJson("/vehicles", tenant.admin().token(), Map.of(
                "driverId", driver.id(), "capacity", 30, "plate", plate, "vehicleType", "BUS"));
        var institution = postJson("/places/institutions", tenant.admin().token(), Map.of(
                "name", "Escola IT", "latitude", -3.73, "longitude", -38.52));
        var point = postJson("/places/board-points", tenant.admin().token(), Map.of(
                "name", "Ponto IT", "latitude", -3.74, "longitude", -38.53));
        return new Resources(UUID.fromString(vehicle.get("id").asString()), plate,
                UUID.fromString(institution.get("id").asString()), UUID.fromString(point.get("id").asString()));
    }

    protected Map<String, Object> routeRequest(Resources resources, String name, List<String> days) {
        return Map.of("name", name, "shift", "MORNING", "daysOfWeek", days,
                "going", "06:30", "goingFinish", "07:30", "return_", "12:00", "returnFinish", "13:00",
                "vehicles", List.of(resources.vehicleId()),
                "institutions", List.of(Map.of("institutionId", resources.institutionId(),
                        "institutionGoing", "07:00", "institutionFinish", "12:00")),
                "boardPoints", List.of(Map.of("boardPointId", resources.pointId(),
                        "boardTimeGoing", "06:40", "boardTimeFinish", "12:20")));
    }

    protected record Account(UUID id, String email, String password, String token) {}
    protected record Tenant(UUID id, Account admin) {}
    protected record Resources(UUID vehicleId, String plate, UUID institutionId, UUID pointId) {}
}
