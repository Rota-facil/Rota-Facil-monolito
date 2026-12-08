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
import org.springframework.security.oauth2.server.authorization.converter.OAuth2ClientRegistrationRegisteredClientConverter;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.util.CollectionUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Configuration
public class OAuth2ClientConfiguration {
    @Value("${oauth2.chatgpt.client-id:}")
    private String legacyClientId;

    @Value("${oauth2.chatgpt.client-secret:}")
    private String legacyClientSecret;

    @Value("${oauth2.chatgpt.redirect-uri:}")
    private String legacyRedirectUri;

    @Bean
    public RegisteredClientRepository registeredClientRepository(
            BCryptPasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate
    ) {
        JdbcRegisteredClientRepository repository = new JdbcRegisteredClientRepository(jdbcTemplate);

        if (!legacyClientId.isBlank() && !legacyClientSecret.isBlank() && !legacyRedirectUri.isBlank()
                && repository.findByClientId(legacyClientId) == null) {
            repository.save(RegisteredClient.withId("legacy-chatgpt-client")
                    .clientId(legacyClientId)
                    .clientName("ChatGPT")
                    .clientSecret("{bcrypt}" + passwordEncoder.encode(legacyClientSecret))
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
                    .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                    .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                    .redirectUri(legacyRedirectUri)
                    .scope("mcp:read")
                    .scope("mcp:write")
                    .scope("offline_access")
                    .clientSettings(ClientSettings.builder()
                            .requireProofKey(true)
                            .requireAuthorizationConsent(true)
                            .build())
                    .tokenSettings(TokenSettings.builder()
                            .accessTokenTimeToLive(Duration.ofMinutes(15))
                            .refreshTokenTimeToLive(Duration.ofDays(30))
                            .reuseRefreshTokens(false)
                            .build())
                    .build());
        }

        return repository;
    }

    @Bean
    public Converter<OAuth2ClientRegistration, RegisteredClient> dynamicRegisteredClientConverter() {
        var converter = new OAuth2ClientRegistrationRegisteredClientConverter();
        converter.setTokenSettingsCustomizer(tokenSettings -> tokenSettings
                .accessTokenTimeToLive(Duration.ofMinutes(15))
                .refreshTokenTimeToLive(Duration.ofDays(30))
                .reuseRefreshTokens(false));
        return registration -> {
            RegisteredClient registeredClient = converter.convert(registration);
            List<String> requestedScopes = registration.getScopes();
            List<String> scopes = new ArrayList<>(CollectionUtils.isEmpty(requestedScopes)
                    ? List.of("mcp:read", "mcp:write")
                    : requestedScopes);
            if (!scopes.contains("offline_access")) {
                scopes.add("offline_access");
            }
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
            if (scopes != null && scopes.stream().anyMatch(scope -> !scope.equals("mcp:read")
                    && !scope.equals("mcp:write")
                    && !scope.equals("offline_access"))) {
                throw new OAuth2AuthenticationException(new OAuth2Error("invalid_scope",
                        "Escopos aceitos: mcp:read, mcp:write e offline_access", null));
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
