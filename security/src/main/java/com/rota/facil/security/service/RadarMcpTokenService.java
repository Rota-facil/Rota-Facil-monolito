package com.rota.facil.security.service;

import com.rota.facil.security.persistence.entities.UserTokenEntity;
import com.rota.facil.security.persistence.repositories.UserTokenRepository;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RadarMcpTokenService {
    private final PrivateKey privateKey;
    private final UserRepository userRepository;
    private final UserTokenRepository userTokenRepository;
    private final JWTService jwtService;

    @Value("${oauth2.issuer}")
    private String issuer;
    @Value("${oauth2.resource-id}")
    private String resourceId;
    @Value("${radar.mcp.token-ttl-seconds:31536000}")
    private long tokenTtlSeconds;

    public String issue(UserEntity currentUser) {
        if (currentUser == null || currentUser.getPrefecture() == null) throw invalidToken();
        UserEntity user = userRepository.findByIdAndPrefectureIdActive(
                currentUser.getId(), currentUser.getPrefecture().getId()).orElseThrow(RadarMcpTokenService::invalidToken);
        requireEligibleAccount(user);
        UserTokenEntity session = userTokenRepository.findByUserId(user.getId()).orElseThrow(RadarMcpTokenService::invalidToken);
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        Instant sessionExpiry = sessionExpiry(session);
        if (!sessionExpiry.isAfter(now)) throw invalidToken();
        if (tokenTtlSeconds <= 0) throw new IllegalStateException("A validade do token MCP deve ser positiva");
        Instant expiresAt = now.plusSeconds(tokenTtlSeconds);
        if (sessionExpiry.isBefore(expiresAt)) expiresAt = sessionExpiry;

        return Jwts.builder()
                .issuer(issuer)
                .subject(user.getId().toString())
                .id(UUID.randomUUID().toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .claim("aud", List.of(resourceId))
                .claim("integration", "radar")
                .claim("userId", user.getId().toString())
                .claim("prefectureId", user.getPrefecture().getId().toString())
                .claim("role", user.getRole().name())
                .claim("scope", "mcp:read mcp:write")
                .claim("sessionHash", sessionHash(session.getAccessToken()))
                .signWith(privateKey, Jwts.SIG.RS256)
                .compact();
    }

    public void validateSession(Jwt token, UserEntity user) {
        requireEligibleAccount(user);
        if (!Objects.equals(token.getClaimAsString("role"), user.getRole().name())) throw invalidToken();
        UserTokenEntity session = userTokenRepository.findByUserId(user.getId()).orElseThrow(RadarMcpTokenService::invalidToken);
        String binding = token.getClaimAsString("sessionHash");
        if (binding == null || !MessageDigest.isEqual(binding.getBytes(StandardCharsets.UTF_8),
                sessionHash(session.getAccessToken()).getBytes(StandardCharsets.UTF_8))
                || !sessionExpiry(session).isAfter(Instant.now())) throw invalidToken();
    }

    private void requireEligibleAccount(UserEntity user) {
        if (!Boolean.TRUE.equals(user.getActive()) || user.getPrefecture() == null
                || !Boolean.TRUE.equals(user.getPrefecture().getActive())
                || (user.getRole() != Role.ADMIN && user.getRole() != Role.SUPERUSER)) throw invalidToken();
    }

    private Instant sessionExpiry(UserTokenEntity session) {
        try {
            return jwtService.extractDate(session.getAccessToken()).toInstant();
        } catch (RuntimeException exception) {
            throw invalidToken();
        }
    }

    private static String sessionHash(String accessToken) {
        if (accessToken == null || accessToken.isBlank()) throw invalidToken();
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(accessToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 indisponível", exception);
        }
    }

    private static OAuth2AuthenticationException invalidToken() {
        return new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_TOKEN);
    }
}
