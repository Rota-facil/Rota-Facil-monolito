package com.rota.facil.security.oauth2.configuration;

import com.rota.facil.security.fixture.UserFixture;
import com.rota.facil.security.fixture.AccountFixture;
import com.rota.facil.security.oauth2.controllers.OAuth2LoginController;
import com.rota.facil.security.service.RotaFacilUserDetailsService;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringJUnitWebConfig(OAuth2ClientRegistrationTest.TestConfiguration.class)
@TestPropertySource(properties = "oauth2.issuer=https://rota-facil.example")
class OAuth2ClientRegistrationTest {
    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UserRepository users;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void registersClientWhenScopeIsOmitted() throws Exception {
        mvc.perform(post("/oauth2/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "client_name": "MCP test client",
                                  "redirect_uris": ["https://client.example/callback"],
                                  "grant_types": ["authorization_code", "refresh_token"],
                                  "response_types": ["code"],
                                  "token_endpoint_auth_method": "none"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.client_id").isNotEmpty())
                .andExpect(jsonPath("$.token_endpoint_auth_method").value("none"))
                .andExpect(jsonPath("$.scope", containsString("mcp:read")));
    }

    @Test
    void publishesOAuthDiscovery() throws Exception {
        mvc.perform(get("/.well-known/oauth-authorization-server"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registration_endpoint").value("https://rota-facil.example/oauth2/register"))
                .andExpect(jsonPath("$.code_challenge_methods_supported", hasItems("S256")))
                .andExpect(jsonPath("$.token_endpoint_auth_methods_supported", hasItems("none")))
                .andExpect(jsonPath("$.scopes_supported", hasItems("mcp:read", "offline_access")));
    }

    @Test
    void rendersLoginFeedbackWhenAccountIsNotFound() throws Exception {
        mvc.perform(post("/oauth2/connect/login").with(csrf())
                        .param("email", "missing@example.test")
                        .param("password", "test-password"))
                .andExpect(redirectedUrl("/oauth2/connect/login?error"));

        mvc.perform(get("/oauth2/connect/login").param("error", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Confira o e-mail e a senha")));
    }

    @Test
    void successfulPasswordLoginResumesSavedAuthorization() throws Exception {
        var user = UserFixture.validUser();
        user.setRole(Role.ADMIN);
        user.setPrefecture(AccountFixture.prefecture());
        user.setPassword(passwordEncoder.encode("test-password"));
        when(users.findByEmailAndActiveTrue(user.getEmail())).thenReturn(Optional.of(user));

        var client = RegisteredClient.withId("test-id")
                .clientId("test-mcp")
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("https://client.example/callback")
                .scope("mcp:read")
                .clientSettings(ClientSettings.builder().requireProofKey(true).build())
                .build();
        when(jdbcTemplate.query(contains("client_id = ?"),
                org.mockito.ArgumentMatchers.<RowMapper<RegisteredClient>>any(), eq(client.getClientId())))
                .thenReturn(List.of(client));

        var authorization = mvc.perform(get("/oauth2/authorize")
                        .accept(MediaType.APPLICATION_JSON)
                        .queryParam("response_type", "code")
                        .queryParam("client_id", client.getClientId())
                        .queryParam("redirect_uri", "https://client.example/callback")
                        .queryParam("scope", "mcp:read")
                        .queryParam("code_challenge", "S256lHxZxb8ZDn4YtqGxjR2WopL1EmCyh9EkMvU5zaQ")
                        .queryParam("code_challenge_method", "S256")
                        .queryParam("state", "test-state"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/oauth2/connect/login"))
                .andReturn();

        var login = mvc.perform(post("/oauth2/connect/login").with(csrf())
                        .session((MockHttpSession) authorization.getRequest().getSession(false))
                        .param("email", user.getEmail())
                        .param("password", "test-password"))
                .andExpect(status().isFound())
                .andReturn();
        var resumed = UriComponentsBuilder.fromUriString(login.getResponse().getRedirectedUrl()).build();
        assertEquals("/oauth2/authorize", resumed.getPath());
        assertEquals(client.getClientId(), resumed.getQueryParams().getFirst("client_id"));
        assertEquals("test-state", resumed.getQueryParams().getFirst("state"));
    }

    @Configuration(proxyBeanMethods = false)
    @EnableWebMvc
    @EnableWebSecurity
    @Import({AuthorizationServerConfiguration.class, OAuth2ClientConfiguration.class,
            OAuth2LoginConfiguration.class, OAuth2LoginController.class, RotaFacilUserDetailsService.class})
    static class TestConfiguration {
        @Bean
        UserRepository userRepository() {
            return mock(UserRepository.class);
        }

        @Bean
        DaoAuthenticationProvider authenticationProvider(RotaFacilUserDetailsService userDetailsService,
                                                         BCryptPasswordEncoder passwordEncoder) {
            var provider = new DaoAuthenticationProvider(userDetailsService);
            provider.setPasswordEncoder(passwordEncoder);
            return provider;
        }

        @Bean
        JdbcTemplate jdbcTemplate() {
            return mock(JdbcTemplate.class);
        }

        @Bean
        BCryptPasswordEncoder passwordEncoder() {
            return new BCryptPasswordEncoder();
        }

        @Bean
        JwtDecoder jwtDecoder() {
            return mock(JwtDecoder.class);
        }
    }
}
