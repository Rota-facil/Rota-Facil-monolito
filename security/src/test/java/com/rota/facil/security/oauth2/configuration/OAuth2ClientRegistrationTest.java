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


    @Test void shouldRenderBrandedLoginAndAcceptItsActualCsrfToken() throws Exception {
        var page = mvc.perform(get("/oauth2/connect/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Painel administrativo do transporte escolar municipal")))
                .andExpect(content().string(containsString("/oauth2/connect/assets/logo.png")))
                .andExpect(content().string(containsString("autocomplete=\"current-password\"")))
                .andReturn();
        var csrfField = java.util.regex.Pattern.compile("name=\"_csrf\" value=\"([^\"]+)\"")
                .matcher(page.getResponse().getContentAsString());
        org.junit.jupiter.api.Assertions.assertTrue(csrfField.find());
        mvc.perform(post("/oauth2/connect/login").session((MockHttpSession)page.getRequest().getSession(false))
                        .param("_csrf", csrfField.group(1)).param("email", "missing@example.test").param("password", "wrong"))
                .andExpect(redirectedUrl("/oauth2/connect/login?error"));
        mvc.perform(get("/oauth2/connect/assets/logo.png")).andExpect(status().isOk())
                .andExpect(content().contentType("image/png"));
        mvc.perform(get("/oauth2/connect/assets/plus-jakarta-sans.woff2")).andExpect(status().isOk());
        mvc.perform(get("/oauth2/connect/assets/unknown.txt")).andExpect(status().isNotFound());
    }

    @Test void shouldRecoverStaleGoogleSessionInsteadOfReturning403() throws Exception {
        var user = UserFixture.validUser();
        var google = com.rota.facil.security.fixture.GoogleLoginFixture.authentication(user, "google-prefecture");
        var client = RegisteredClient.withId("stale-google-id").clientId("stale-google-client")
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("https://client.example/callback").scope("mcp:read")
                .clientSettings(ClientSettings.builder().requireProofKey(true).build()).build();
        when(jdbcTemplate.query(contains("client_id = ?"),
                org.mockito.ArgumentMatchers.<RowMapper<RegisteredClient>>any(), eq(client.getClientId())))
                .thenReturn(List.of(client));
        var result = mvc.perform(get("/oauth2/authorize")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication(google))
                        .queryParam("response_type", "code").queryParam("client_id", client.getClientId())
                        .queryParam("redirect_uri", "https://client.example/callback").queryParam("scope", "mcp:read")
                        .queryParam("code_challenge", "S256lHxZxb8ZDn4YtqGxjR2WopL1EmCyh9EkMvU5zaQ")
                        .queryParam("code_challenge_method", "S256").queryParam("state", "stale-state"))
                .andExpect(redirectedUrl("/oauth2/connect/login?ineligible")).andReturn();
        var saved = new org.springframework.security.web.savedrequest.HttpSessionRequestCache()
                .getRequest(result.getRequest(), result.getResponse());
        org.junit.jupiter.api.Assertions.assertNotNull(saved);
        org.junit.jupiter.api.Assertions.assertTrue(saved.getRedirectUrl().contains("state=stale-state"));
    }


    @Test void shouldCompleteAuthorizationAfterMunicipalGoogleLogin() throws Exception {
        var user = UserFixture.validUser();
        user.setRole(Role.ADMIN);
        user.setPrefecture(AccountFixture.prefecture());
        when(users.findByEmailAndActiveTrue(user.getEmail())).thenReturn(Optional.of(user));
        var client = RegisteredClient.withId("google-flow-id").clientId("google-flow-client")
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("https://client.example/callback").scope("mcp:read")
                .clientSettings(ClientSettings.builder().requireProofKey(true).build()).build();
        when(jdbcTemplate.query(contains("client_id = ?"),
                org.mockito.ArgumentMatchers.<RowMapper<RegisteredClient>>any(), eq(client.getClientId())))
                .thenReturn(List.of(client));
        var authorization = mvc.perform(get("/oauth2/authorize")
                        .queryParam("response_type", "code").queryParam("client_id", client.getClientId())
                        .queryParam("redirect_uri", "https://client.example/callback").queryParam("scope", "mcp:read")
                        .queryParam("code_challenge", "S256lHxZxb8ZDn4YtqGxjR2WopL1EmCyh9EkMvU5zaQ")
                        .queryParam("code_challenge_method", "S256").queryParam("state", "google-state"))
                .andExpect(redirectedUrl("/oauth2/connect/login")).andReturn();
        var callback = new org.springframework.mock.web.MockHttpServletRequest("GET", "/login/oauth2/code/google-prefecture");
        callback.setSession(authorization.getRequest().getSession(false));
        var response = new org.springframework.mock.web.MockHttpServletResponse();
        var handler = new com.rota.facil.security.business.useCases.auth.LoginWithGoogleSuccessUseCase(
                org.mockito.Mockito.mock(com.rota.facil.security.business.helpers.FindUserTokenByUserIdHelper.class), users,
                org.mockito.Mockito.mock(com.rota.facil.security.persistence.repositories.UserTokenRepository.class),
                org.mockito.Mockito.mock(com.rota.facil.security.persistence.repositories.TokenCompleteGoogleLoginRepository.class),
                org.mockito.Mockito.mock(com.rota.facil.security.service.JWTService.class));
        handler.onAuthenticationSuccess(callback, response,
                com.rota.facil.security.fixture.GoogleLoginFixture.authentication(user, "google-prefecture"));
        var completed = mvc.perform(get(java.net.URI.create(response.getRedirectedUrl()))
                        .session((MockHttpSession)callback.getSession(false)))
                .andExpect(status().isFound()).andReturn();
        var redirect = UriComponentsBuilder.fromUriString(completed.getResponse().getRedirectedUrl()).build();
        assertEquals("client.example", redirect.getHost());
        assertEquals("google-state", redirect.getQueryParams().getFirst("state"));
        org.junit.jupiter.api.Assertions.assertNotNull(redirect.getQueryParams().getFirst("code"));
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
