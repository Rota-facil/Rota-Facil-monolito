package com.rota.facil.security.oauth2.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class OAuth2LoginConfiguration {

    @Bean
    @Order(2)
    public SecurityFilterChain oauth2LoginSecurityFilterChain(
            HttpSecurity http,
            AuthenticationProvider authenticationProvider
    ) throws Exception {

        return http
                .securityMatcher("/oauth2/connect/**")
                .authenticationProvider(authenticationProvider)
                .authorizeHttpRequests(authorize ->
                        authorize
                                .requestMatchers("/oauth2/connect/login", "/oauth2/connect/assets/**")
                                .permitAll()
                                .anyRequest()
                                .authenticated()
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED
                        )
                )
                .formLogin(form ->
                        form
                                .loginPage("/oauth2/connect/login")
                                .loginProcessingUrl("/oauth2/connect/login")
                                .usernameParameter("email")
                                .passwordParameter("password")
                                .successHandler(new OAuth2ConnectLoginSuccessHandler())
                                .permitAll()
                )
                .build();
    }
}
