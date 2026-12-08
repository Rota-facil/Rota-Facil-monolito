package com.rota.facil.security.oauth2.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2ClientRegistration;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientRegistrationAuthenticationContext;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientRegistrationAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientRegistrationAuthenticationValidator;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;

import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;

@Configuration
public class OAuth2ClientConfiguration {

    @Bean
    public Converter<OAuth2ClientRegistration, RegisteredClient> dynamicRegisteredClientConverter() {
        var converter = new org.springframework.security.oauth2.server.authorization.converter
                .OAuth2ClientRegistrationRegisteredClientConverter();
        converter.setTokenSettingsCustomizer(tokenSettings -> tokenSettings
                .accessTokenTimeToLive(Duration.ofMinutes(15))
                .refreshTokenTimeToLive(Duration.ofDays(30))
                .reuseRefreshTokens(false));
        return registration -> {
            RegisteredClient registeredClient = converter.convert(registration);
            List<String> requestedScopes = registration.getScopes();
            List<String> scopes = requestedScopes.isEmpty()
                    ? List.of("mcp:read", "mcp:write")
                    : requestedScopes;
            return RegisteredClient.from(registeredClient)
                    .scopes(currentScopes -> {
                        currentScopes.clear();
                        currentScopes.addAll(scopes);
                    })
                    .build();
        };
    }

    @Bean
    public Consumer<OAuth2ClientRegistrationAuthenticationContext> dynamicClientRegistrationValidator() {
        return context -> {
            OAuth2ClientRegistrationAuthenticationValidator.DEFAULT_REDIRECT_URI_VALIDATOR.accept(context);
            OAuth2ClientRegistrationAuthenticationValidator.DEFAULT_JWK_SET_URI_VALIDATOR.accept(context);

            OAuth2ClientRegistrationAuthenticationToken authentication = context.getAuthentication();
            List<String> scopes = authentication.getClientRegistration().getScopes();
            if (scopes.stream().anyMatch(scope -> !scope.equals("mcp:read") && !scope.equals("mcp:write"))) {
                throw new OAuth2AuthenticationException(new OAuth2Error("invalid_scope"),
                        "Somente os scopes mcp:read e mcp:write são permitidos");
            }
        };
    }

    @Bean
    public OAuth2AuthorizationService authorizationService(JdbcTemplate jdbcTemplate, RegisteredClientRepository repository) {
        return new JdbcOAuth2AuthorizationService(jdbcTemplate, repository);
    }

    @Bean
    public OAuth2AuthorizationConsentService authorizationConsentService(JdbcTemplate jdbcTemplate, RegisteredClientRepository repository) {
        return new JdbcOAuth2AuthorizationConsentService(jdbcTemplate, repository);
    }
}
