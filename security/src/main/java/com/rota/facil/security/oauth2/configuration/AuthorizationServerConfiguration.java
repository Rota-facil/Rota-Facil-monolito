package com.rota.facil.security.oauth2.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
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
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import java.util.function.Consumer;

@Configuration
public class AuthorizationServerConfiguration {

    @Value("${oauth2.issuer}")
    private String issuer;

    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(
            HttpSecurity http,
            AuthorizationServerSettings settings,
            OAuth2AuthorizationService authorizationService,
            OAuth2AuthorizationConsentService authorizationConsentService,
            RegisteredClientRepository registeredClientRepository,
            Converter<OAuth2ClientRegistration, RegisteredClient> dynamicRegisteredClientConverter,
            Consumer<OAuth2ClientRegistrationAuthenticationContext> dynamicClientRegistrationValidator
    ) throws Exception {

        OAuth2AuthorizationServerConfigurer authorizationServer = new OAuth2AuthorizationServerConfigurer();
        var browserAuthorization = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.GET, settings.getAuthorizationEndpoint());
        var authorizationRequestCache = new HttpSessionRequestCache();
        authorizationRequestCache.setRequestMatcher(browserAuthorization);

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
                                                builder.clientRegistrationEndpoint(issuer + "/oauth2/register")
                                                        .scope("mcp:read")
                                                        .scope("mcp:write")
                                                        .scope("offline_access")
                                                        .claim("token_endpoint_auth_methods_supported",
                                                                java.util.List.of("none", "client_secret_basic", "client_secret_post"))))
                )
                .authorizeHttpRequests(authorize ->
                        authorize
                                .requestMatchers("/.well-known/**", "/oauth2/jwks", "/oauth2/register")
                                .permitAll()
                                .requestMatchers(settings.getAuthorizationEndpoint())
                                .hasAnyRole("ADMIN", "SUPERUSER")
                                .anyRequest()
                                .authenticated()
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED
                        )
                )
                .requestCache(cache -> cache.requestCache(authorizationRequestCache))
                .exceptionHandling(exception ->
                        exception.accessDeniedHandler((request, response, denied) -> {
                            if (!browserAuthorization.matches(request)) {
                                response.sendError(403);
                                return;
                            }
                            // Clear stale Google sessions without losing the original OAuth/PKCE request.
                            authorizationRequestCache.saveRequest(request, response);
                            var context = SecurityContextHolder.createEmptyContext();
                            SecurityContextHolder.setContext(context);
                            new HttpSessionSecurityContextRepository().saveContext(context, request, response);
                            response.sendRedirect(request.getContextPath() + "/oauth2/connect/login?ineligible");
                        }).defaultAuthenticationEntryPointFor(
                                new LoginUrlAuthenticationEntryPoint("/oauth2/connect/login"),
                                browserAuthorization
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
