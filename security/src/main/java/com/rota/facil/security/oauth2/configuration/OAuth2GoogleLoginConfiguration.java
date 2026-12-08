package com.rota.facil.security.oauth2.configuration;

import com.rota.facil.security.business.useCases.auth.LoginWithGoogleSuccessUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class OAuth2GoogleLoginConfiguration {
    private final LoginWithGoogleSuccessUseCase loginWithGoogleSuccessUseCase;

    @Bean
    @Order(2)
    public SecurityFilterChain oauth2GoogleLoginSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .securityMatcher("/oauth2/authorization/google-prefecture", "/login/oauth2/code/google-prefecture")
                .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll())
                .oauth2Login(oauth2 -> oauth2.successHandler(loginWithGoogleSuccessUseCase))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .build();
    }
}
