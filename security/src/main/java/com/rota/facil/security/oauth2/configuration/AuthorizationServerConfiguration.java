package com.rota.facil.security.oauth2.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientRegistrationAuthenticationProvider;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2ClientRegistrationAuthenticationContext;
import org.springframework.security.oauth2.server.authorization.OAuth2ClientRegistration;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;
import org.springframework.http.MediaType;

import java.util.function.Consumer;

@Configuration
public class AuthorizationServerConfiguration {

    @Value("${oauth2.issuer}")
    private String issuer;

    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(
            HttpSecurity http,
            OAuth2AuthorizationService authorizationService,
            OAuth2AuthorizationConsentService authorizationConsentService,
            RegisteredClientRepository registeredClientRepository,
            Converter<OAuth2ClientRegistration, RegisteredClient> dynamicRegisteredClientConverter,
            Consumer<OAuth2ClientRegistrationAuthenticationContext> dynamicClientRegistrationValidator
    ) throws Exception {

        OAuth2AuthorizationServerConfigurer authorizationServer = new OAuth2AuthorizationServerConfigurer();

        return http
                .securityMatcher(
                        authorizationServer.getEndpointsMatcher()
                )
                .with(
                        authorizationServer,
                        configurer -> configurer
                                .registeredClientRepository(registeredClientRepository)
                                .authorizationService(authorizationService)
                                .authorizationConsentService(authorizationConsentService)
                                .clientRegistrationEndpoint(registration -> registration
                                        .openRegistrationAllowed(true)
                                        .authenticationProviders(providers -> providers.forEach(provider -> {
                                            if (provider instanceof OAuth2ClientRegistrationAuthenticationProvider clientRegistrationProvider) {
                                                clientRegistrationProvider.setRegisteredClientConverter(dynamicRegisteredClientConverter);
                                                clientRegistrationProvider.setAuthenticationValidator(dynamicClientRegistrationValidator);
                                            }
                                        })))
                                .authorizationServerMetadataEndpoint(metadata -> metadata
                                        .authorizationServerMetadataCustomizer(builder ->
                                                builder.clientRegistrationEndpoint(issuer + "/oauth2/register")))
                )
                .authorizeHttpRequests(authorize ->
                        authorize
                                .requestMatchers("/.well-known/**", "/oauth2/jwks", "/oauth2/register")
                                .permitAll()
                                .requestMatchers("/oauth2/authorize")
                                .hasAnyRole("ADMIN", "SUPERUSER")
                                .anyRequest()
                                .authenticated()
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED
                        )
                )
                .exceptionHandling(exception ->
                        exception.defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint(
                                        "/oauth2/connect/login"
                                ),
                                new MediaTypeRequestMatcher(
                                        MediaType.TEXT_HTML
                                )
                        )
                )
                .build();
    }

    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        return AuthorizationServerSettings.builder()
                .issuer(issuer)
                .build();
    }
}
