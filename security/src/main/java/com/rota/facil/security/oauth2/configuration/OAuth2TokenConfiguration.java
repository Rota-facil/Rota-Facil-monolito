package com.rota.facil.security.oauth2.configuration;

import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.security.user.details.AuthenticatedUser;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class OAuth2TokenConfiguration {
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;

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

            Object principalObject = context.getPrincipal().getPrincipal();
            UserEntity principal = principalObject instanceof AuthenticatedUser authenticatedUser
                    ? authenticatedUser.getUser()
                    : principalObject instanceof UserEntity user
                    ? user
                    : this.fetchAuthenticatedUserPropertiesHelper.execute();

            if (!Boolean.TRUE.equals(principal.getActive())
                    || principal.getPrefecture() == null
                    || principal.getRole() == null) {
                throw new IllegalStateException("Usuário não elegível para a integração MCP");
            }

            context.getClaims()
                    .claim("integration", "chatgpt")
                    .claim("userId", principal.getId())
                    .claim("prefectureId", principal.getPrefecture().getId())
                    .claim("role", principal.getRole().name())
                    .claim("aud", List.of(resourceId));
        };
    }
}
