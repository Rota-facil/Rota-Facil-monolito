package com.rota.facil.configurations;

import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.security.oauth2.configuration.OAuth2ClientConfiguration;
import com.rota.facil.security.oauth2.configuration.OAuth2ConnectLoginSuccessHandler;
import com.rota.facil.security.oauth2.configuration.OAuth2TokenConfiguration;
import com.rota.facil.security.user.details.AuthenticatedUser;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationCode;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.Principal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@EnabledIfEnvironmentVariable(named = "ROTA_OAUTH_TEST_JDBC_URL", matches = "jdbc:postgresql:.*")
class OAuth2PostgresPersistenceTest {
    @Test
    void migratesExistingDataAndReloadsPendingConsent() throws Exception {
        try (var connection = DriverManager.getConnection(System.getenv("ROTA_OAUTH_TEST_JDBC_URL"))) {
            connection.setAutoCommit(false);
            try {
                var dataSource = new SingleConnectionDataSource(connection, true);
                var jdbc = new JdbcTemplate(dataSource);
                String schema = "oauth_test_" + UUID.randomUUID().toString().replace("-", "");
                jdbc.execute("CREATE SCHEMA " + schema);
                jdbc.execute("SET LOCAL search_path TO " + schema);

                applyMigration(connection, "V1.3.14__create_oauth2_authorization_tables.sql");
                jdbc.update("""
                        INSERT INTO oauth2_authorization
                        (id, registered_client_id, principal_name, authorization_grant_type, attributes)
                        VALUES ('existing', 'client', 'manager', 'authorization_code', convert_to(?, 'UTF8'))
                        """, "{\"name\":\"João\"}");
                applyMigration(connection, "V1.3.15__use_text_for_oauth2_authorization_payloads.sql");
                assertEquals("{\"name\":\"João\"}", jdbc.queryForObject(
                        "SELECT attributes FROM oauth2_authorization WHERE id = 'existing'", String.class));

                var clients = new JdbcRegisteredClientRepository(jdbc);
                var client = RegisteredClient.withId("client")
                        .clientId("mcp-test")
                        .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                        .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                        .redirectUri("https://client.example/callback")
                        .scope("mcp:read")
                        .build();
                clients.save(client);
                var authorizations = new OAuth2ClientConfiguration().authorizationService(jdbc, clients);

                var user = UserEntity.builder()
                        .id(UUID.randomUUID())
                        .name("Gestor de teste")
                        .email("manager@example.test")
                        .role(Role.ADMIN)
                        .password("test-hash-never-stored-in-authorization")
                        .prefecture(PrefectureEntity.builder().id(UUID.randomUUID()).build())
                        .build();
                var authentication = loginForOAuth(user);
                var pendingConsent = OAuth2Authorization.withRegisteredClient(client)
                        .principalName(authentication.getName())
                        .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                        .authorizedScopes(Set.of("mcp:read"))
                        .attribute(Principal.class.getName(), authentication)
                        .attribute(OAuth2ParameterNames.STATE, "pending-consent-state")
                        .build();

                authorizations.save(pendingConsent);
                var restored = authorizations.findByToken("pending-consent-state",
                        new OAuth2TokenType(OAuth2ParameterNames.STATE));
                assertNotNull(restored);
                assertEquals(pendingConsent.getId(), restored.getId());
                Authentication restoredPrincipal = restored.getAttribute(Principal.class.getName());
                assertEquals(user.getId().toString(), restoredPrincipal.getPrincipal());
                assertEquals(user.getPrefecture().getId().toString(), restoredPrincipal.getDetails());
                assertFalse(jdbc.queryForObject(
                        "SELECT attributes FROM oauth2_authorization WHERE id = ?",
                        String.class, restored.getId()).contains(user.getPassword()));

                var issuedAt = Instant.now();
                var code = new OAuth2AuthorizationCode("test-authorization-code", issuedAt, issuedAt.plusSeconds(60));
                authorizations.save(OAuth2Authorization.from(restored).token(code).build());
                var codeAuthorization = authorizations.findByToken(code.getTokenValue(),
                        new OAuth2TokenType(OAuth2ParameterNames.CODE));
                assertNotNull(codeAuthorization);
                assertEquals(pendingConsent.getId(), codeAuthorization.getId());

                var users = mock(UserRepository.class);
                when(users.findByIdAndPrefectureIdActive(user.getId(), user.getPrefecture().getId()))
                        .thenReturn(Optional.of(user));
                var tokens = new OAuth2TokenConfiguration(users);
                ReflectionTestUtils.setField(tokens, "resourceId", "https://rota-facil.example/mcp");
                var claims = JwtClaimsSet.builder();
                var jwt = JwtEncodingContext.with(JwsHeader.with(SignatureAlgorithm.RS256), claims)
                        .registeredClient(client)
                        .principal(codeAuthorization.getAttribute(Principal.class.getName()))
                        .authorization(codeAuthorization)
                        .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                        .tokenType(OAuth2TokenType.ACCESS_TOKEN)
                        .build();
                tokens.jwtCustomizer().customize(jwt);
                assertEquals(user.getId(), claims.build().getClaim("userId"));
                assertEquals(user.getPrefecture().getId(), claims.build().getClaim("prefectureId"));
            } finally {
                connection.rollback();
            }
        }
    }

    private Authentication loginForOAuth(UserEntity user) throws Exception {
        var principal = new AuthenticatedUser(user);
        var passwordLogin = UsernamePasswordAuthenticationToken.authenticated(
                principal, null, principal.getAuthorities());
        var request = new MockHttpServletRequest();
        try {
            new OAuth2ConnectLoginSuccessHandler().onAuthenticationSuccess(
                    request, new MockHttpServletResponse(), passwordLogin);
            return new HttpSessionSecurityContextRepository().loadDeferredContext(request).get().getAuthentication();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void applyMigration(Connection connection, String migration) throws SQLException {
        new ResourceDatabasePopulator(new ClassPathResource("db.migration/" + migration)).populate(connection);
    }
}
