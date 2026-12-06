package com.rota.facil.security.fixture;

import com.rota.facil.security.http.dto.request.user.AuthLoginRequest;
import com.rota.facil.security.persistence.entities.UserTokenEntity;
import com.rota.facil.security.user.details.AuthenticatedUser;
import com.rota.facil.users.persistence.entities.UserEntity;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;

public final class LoginFixture {

    private LoginFixture() {
    }

    public static AuthLoginRequest validRequest() {
        return new AuthLoginRequest(
                "usuario@example.com",
                "senha-ficticia"
        );
    }

    public static AuthLoginRequest invalidRequest() {
        return new AuthLoginRequest(
                "usuario@example.com",
                "senha-incorreta"
        );
    }

    public static AuthenticatedUser authenticatedUser(UserEntity user) {
        return new AuthenticatedUser(user);
    }

    public static Authentication authenticationResult(UserEntity user) {
        return new UsernamePasswordAuthenticationToken(
                authenticatedUser(user),
                null,
                List.of()
        );
    }

    public static UserTokenEntity userToken(UserEntity user) {
        UserTokenEntity token = new UserTokenEntity();

        token.setAccessToken("access-token-test");
        token.setRefreshToken("refresh-token-test");
        token.setUser(user);

        return token;
    }
}