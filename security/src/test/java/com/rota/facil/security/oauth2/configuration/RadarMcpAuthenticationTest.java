package com.rota.facil.security.oauth2.configuration;

import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.security.business.helpers.FindUserTokenByAccessTokenHelper;
import com.rota.facil.security.persistence.entities.UserTokenEntity;
import com.rota.facil.security.persistence.repositories.UserTokenRepository;
import com.rota.facil.security.service.JWTService;
import com.rota.facil.security.service.RadarMcpTokenService;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.security.*;
import java.time.Instant;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringJUnitWebConfig(RadarMcpAuthenticationTest.Config.class)
@TestPropertySource(properties = {
        "oauth2.issuer=https://rota-facil.example", "oauth2.resource-id=https://rota-facil.example/mcp",
        "oauth2.protected-resource-metadata-url=https://rota-facil.example/.well-known/oauth-protected-resource",
        "radar.mcp.token-ttl-seconds=31536000"
})
class RadarMcpAuthenticationTest {
    private static final String ISSUER = "https://rota-facil.example";
    private static final String RESOURCE = ISSUER + "/mcp";
    @Autowired WebApplicationContext context;
    @Autowired UserRepository users;
    @Autowired UserTokenRepository sessions;
    @Autowired RadarMcpTokenService tokens;
    @Autowired JwtDecoder decoder;
    @Autowired PrivateKey key;
    private MockMvc mvc;
    private UserEntity user;
    private UserTokenEntity session;

    @BeforeEach void setup() {
        reset(users, sessions);
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        user = UserEntity.builder().id(UUID.randomUUID()).role(Role.ADMIN)
                .prefecture(PrefectureEntity.builder().id(UUID.randomUUID()).build()).build();
        when(users.findByIdAndPrefectureIdActive(user.getId(), user.getPrefecture().getId())).thenReturn(Optional.of(user));
        session = UserTokenEntity.builder().id(UUID.randomUUID()).user(user)
                .accessToken(loginToken(Instant.now().plusSeconds(63072000))).build();
        when(sessions.findByUserId(user.getId())).thenReturn(Optional.of(session));
    }

    @Test void shouldIssueDedicatedTokenBoundToUserPrefectureAndSession() throws Exception {
        Instant before = Instant.now();
        String encoded = tokens.issue(user);
        var jwt = decoder.decode(encoded);
        assertEquals(ISSUER, jwt.getIssuer().toString());
        assertEquals(List.of(RESOURCE), jwt.getAudience());
        assertEquals(user.getId().toString(), jwt.getSubject());
        assertEquals(user.getId().toString(), jwt.getClaimAsString("userId"));
        assertEquals(user.getPrefecture().getId().toString(), jwt.getClaimAsString("prefectureId"));
        assertEquals("mcp:read mcp:write", jwt.getClaimAsString("scope"));
        assertEquals("radar", jwt.getClaimAsString("integration"));
        assertEquals(31536000, jwt.getExpiresAt().getEpochSecond() - jwt.getIssuedAt().getEpochSecond());
        assertTrue(jwt.getExpiresAt().isAfter(before.plusSeconds(31535998)));
        assertNotEquals(session.getAccessToken(), encoded);
        assertFalse(jwt.getClaims().containsValue(session.getAccessToken()));
        assertNotEquals(encoded, tokens.issue(user));
        mvc.perform(post("/mcp").header("Authorization", "Bearer " + encoded))
                .andExpect(status().isOk()).andExpect(content().string(user.getId().toString()));
        mvc.perform(post("/mcp/write").header("Authorization", "Bearer " + encoded)).andExpect(status().isOk());
    }

    @Test void shouldBoundDelegationToParentSessionExpiry() {
        Instant expiry = Instant.now().plusSeconds(120).truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        session.setAccessToken(loginToken(expiry));
        assertEquals(expiry, decoder.decode(tokens.issue(user)).getExpiresAt());
    }

    @Test void shouldRejectLoginTokenAtMcp() throws Exception {
        mvc.perform(post("/mcp").header("Authorization", "Bearer " + session.getAccessToken())).andExpect(status().isUnauthorized());
    }

    @Test void shouldInvalidateDelegationOnLogoutOrLoginRotation() throws Exception {
        String encoded = tokens.issue(user);
        when(sessions.findByUserId(user.getId())).thenReturn(Optional.empty());
        mvc.perform(post("/mcp").header("Authorization", "Bearer " + encoded)).andExpect(status().isUnauthorized());
        when(sessions.findByUserId(user.getId())).thenReturn(Optional.of(session));
        session.setAccessToken(loginToken(Instant.now().plusSeconds(900)));
        mvc.perform(post("/mcp").header("Authorization", "Bearer " + encoded)).andExpect(status().isUnauthorized());
    }

    @Test void shouldRejectDisabledAccountPrefectureAndChangedRole() throws Exception {
        String encoded = tokens.issue(user);
        user.setActive(false);
        mvc.perform(post("/mcp").header("Authorization", "Bearer " + encoded)).andExpect(status().isUnauthorized());
        user.setActive(true);
        user.getPrefecture().setActive(false);
        mvc.perform(post("/mcp").header("Authorization", "Bearer " + encoded)).andExpect(status().isUnauthorized());
        user.getPrefecture().setActive(true);
        user.setRole(Role.STUDENT);
        mvc.perform(post("/mcp").header("Authorization", "Bearer " + encoded)).andExpect(status().isUnauthorized());
    }

    @ParameterizedTest @EnumSource(value = Role.class, names = {"STUDENT", "DRIVER"})
    void shouldNotDelegateAdminScopesToOtherProfiles(Role role) {
        user.setRole(role);
        assertThrows(OAuth2AuthenticationException.class, () -> tokens.issue(user));
    }

    @Test void shouldRejectMissingOrExpiredLoginSessions() {
        when(sessions.findByUserId(user.getId())).thenReturn(Optional.empty());
        assertThrows(OAuth2AuthenticationException.class, () -> tokens.issue(user));
        when(sessions.findByUserId(user.getId())).thenReturn(Optional.of(session));
        session.setAccessToken(loginToken(Instant.now().minusSeconds(600)));
        assertThrows(OAuth2AuthenticationException.class, () -> tokens.issue(user));
    }

    @Test void shouldPreserveExternalOAuthAndEnforceToolScopes() throws Exception {
        String external = oauthToken(ISSUER, RESOURCE, "mcp:read", Instant.now().plusSeconds(300), user.getPrefecture().getId().toString());
        mvc.perform(post("/mcp").header("Authorization", "Bearer " + external)).andExpect(status().isOk());
        mvc.perform(post("/mcp/write").header("Authorization", "Bearer " + external)).andExpect(status().isForbidden());
        verifyNoInteractions(sessions);
    }

    @Test void shouldRejectWrongIssuerAudienceExpiryAndPrefecture() throws Exception {
        for (String encoded : List.of(
                oauthToken("https://other.example", RESOURCE, "mcp:read", Instant.now().plusSeconds(300), user.getPrefecture().getId().toString()),
                oauthToken(ISSUER, "https://other.example/mcp", "mcp:read", Instant.now().plusSeconds(300), user.getPrefecture().getId().toString()),
                oauthToken(ISSUER, RESOURCE, "mcp:read", Instant.now().minusSeconds(600), user.getPrefecture().getId().toString()),
                oauthToken(ISSUER, RESOURCE, "mcp:read", Instant.now().plusSeconds(300), UUID.randomUUID().toString()))) {
            mvc.perform(post("/mcp").header("Authorization", "Bearer " + encoded)).andExpect(status().isUnauthorized());
        }
    }

    private String loginToken(Instant expiry) {
        return Jwts.builder().subject("test@example.com").id(UUID.randomUUID().toString())
                .issuedAt(Date.from(Instant.now())).expiration(Date.from(expiry)).signWith(key, Jwts.SIG.RS256).compact();
    }

    private String oauthToken(String issuer, String audience, String scope, Instant expiry, String prefectureId) {
        return Jwts.builder().issuer(issuer).subject(user.getId().toString())
                .claim("aud", List.of(audience)).claim("scope", scope).claim("userId", user.getId().toString())
                .claim("prefectureId", prefectureId).claim("integration", "chatgpt")
                .issuedAt(Date.from(Instant.now())).expiration(Date.from(expiry)).signWith(key, Jwts.SIG.RS256).compact();
    }

    @Configuration @EnableWebSecurity @EnableWebMvc
    @Import({McpResourceServerConfiguration.class, Endpoint.class})
    static class Config {
        @Bean UserRepository users() { return mock(UserRepository.class); }
        @Bean UserTokenRepository sessions() { return mock(UserTokenRepository.class); }
        @Bean KeyPair keys() throws Exception { var generator = KeyPairGenerator.getInstance("RSA"); generator.initialize(2048); return generator.generateKeyPair(); }
        @Bean PrivateKey privateKey(KeyPair keys) { return keys.getPrivate(); }
        @Bean PublicKey publicKey(KeyPair keys) { return keys.getPublic(); }
        @Bean JWTService jwtService(KeyPair keys, UserTokenRepository sessions) {
            return new JWTService(keys.getPublic(), keys.getPrivate(), sessions, mock(FindUserTokenByAccessTokenHelper.class));
        }
        @Bean RadarMcpTokenService tokens(PrivateKey key, UserRepository users, UserTokenRepository sessions, JWTService jwtService) {
            return new RadarMcpTokenService(key, users, sessions, jwtService);
        }
    }

    @RestController static class Endpoint {
        @PostMapping("/mcp") String read(@AuthenticationPrincipal UserEntity user) { return user.getId().toString(); }
        @PreAuthorize("hasAuthority('SCOPE_mcp:write')")
        @PostMapping("/mcp/write") String write() { return "ok"; }
    }
}
