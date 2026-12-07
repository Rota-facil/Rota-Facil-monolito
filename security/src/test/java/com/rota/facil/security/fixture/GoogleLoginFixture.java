package com.rota.facil.security.fixture;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.security.http.dto.request.google.CompleteGoogleLoginRequest;
import com.rota.facil.security.persistence.entities.TokenCompleteGoogleLoginEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.*;
import java.time.LocalDateTime;
public final class GoogleLoginFixture {
    private GoogleLoginFixture() {}
    public static CompleteGoogleLoginRequest request(PrefectureEntity prefecture) {
        return new CompleteGoogleLoginRequest(prefecture.getId(), "12345678909");
    }
    public static TokenCompleteGoogleLoginEntity pending(UserEntity user, LocalDateTime expiration) {
        return TokenCompleteGoogleLoginEntity.builder().user(user).pendingToken(UUID.randomUUID()).expiration(expiration).build();
    }
    public static OAuth2AuthenticationToken authentication(UserEntity user, String registration) {
        var authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
        var principal = new DefaultOAuth2User(authorities, Map.of("email", user.getEmail(), "name", user.getName()), "email");
        return new OAuth2AuthenticationToken(principal, authorities, registration);
    }
}
