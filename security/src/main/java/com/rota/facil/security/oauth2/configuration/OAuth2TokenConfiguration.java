package com.rota.facil.security.oauth2.configuration;

import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

import java.util.List;
import java.util.UUID;

@Configuration
@RequiredArgsConstructor
public class OAuth2TokenConfiguration {
    private final UserRepository userRepository;

    @Value("${oauth2.resource-id}")
    private String resourceId;

    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> jwtCustomizer() {

        return context -> {

            if (!OAuth2TokenType.ACCESS_TOKEN.equals(
                    context.getTokenType()
            )) {
                return;
            }

            UserEntity principal = loadMunicipalAccount(context.getPrincipal());

            context.getClaims()
                    .claim("integration", "chatgpt")
                    .claim("userId", principal.getId())
                    .claim("prefectureId", principal.getPrefecture().getId())
                    .claim("role", principal.getRole().name())
                    .claim("aud", List.of(resourceId));
        };
    }

    private UserEntity loadMunicipalAccount(Authentication authentication) {
        if (authentication == null
                || !(authentication.getPrincipal() instanceof String userId)
                || !(authentication.getDetails() instanceof String prefectureId)) {
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_GRANT);
        }

        UUID accountId;
        UUID municipalityId;
        try {
            accountId = UUID.fromString(userId);
            municipalityId = UUID.fromString(prefectureId);
        } catch (IllegalArgumentException exception) {
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_GRANT);
        }
        return userRepository.findByIdAndPrefectureIdActive(accountId, municipalityId)
                .filter(user -> user.getRole() == Role.ADMIN || user.getRole() == Role.SUPERUSER)
                .orElseThrow(() -> new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_GRANT));
    }
}
