package com.rota.facil.security.oauth2.configuration;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class OAuth2KeyConfiguration {

    @Bean
    public JWKSource<SecurityContext> jwkSource(
            PublicKey publicKey,
            PrivateKey privateKey
    ) {

        RSAKey rsaKey = new RSAKey.Builder(
                (RSAPublicKey) publicKey
        )
                .privateKey((RSAPrivateKey) privateKey)
                .keyID("rota-facil-oauth2-key")
                .build();

        JWKSet jwkSet = new JWKSet(rsaKey);

        return (jwkSelector, securityContext) ->
                jwkSelector.select(jwkSet);
    }
}