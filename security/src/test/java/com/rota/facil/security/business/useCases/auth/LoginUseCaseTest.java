package com.rota.facil.security.business.useCases.auth;

import com.rota.facil.security.http.dto.request.user.AuthLoginRequest;
import com.rota.facil.security.http.dto.response.token.TokenResponse;
import com.rota.facil.security.persistence.entities.UserTokenEntity;
import com.rota.facil.security.service.JWTService;
import com.rota.facil.security.user.details.AuthenticatedUser;
import com.rota.facil.users.persistence.entities.UserEntity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginUseCaseTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JWTService jwtService;

    @Mock
    private UserEntity user;

    @InjectMocks
    private LoginUseCase loginUseCase;

    private AuthLoginRequest request;
    private AuthenticatedUser authenticatedUser;
    private UserTokenEntity userToken;

    @BeforeEach
    void setUp() {

        request = new AuthLoginRequest(
                "usuario@example.com",
                "senha-ficticia"
        );

        authenticatedUser = new AuthenticatedUser(user);

        userToken = new UserTokenEntity();
        userToken.setAccessToken("access-token-test");
        userToken.setRefreshToken("refresh-token-test");
        userToken.setUser(user);
    }

    @Test
    @DisplayName("Deve realizar login com sucesso")
    void shouldLoginSuccessfully() {

        // Arrange
        Authentication authenticationResult =
                new UsernamePasswordAuthenticationToken(
                        authenticatedUser,
                        null,
                        List.of()
                );

        when(authenticationManager.authenticate(
                any(Authentication.class)
        )).thenReturn(authenticationResult);

        when(jwtService.generateTokenForNewUser(user))
                .thenReturn(userToken);

        // Act
        TokenResponse response = loginUseCase.execute(request);

        // Assert
        assertNotNull(response);

        assertEquals(
                userToken.getAccessToken(),
                response.accessToken()
        );

        assertEquals(
                userToken.getRefreshToken(),
                response.refreshToken()
        );

        ArgumentCaptor<Authentication> authenticationCaptor =
                ArgumentCaptor.forClass(Authentication.class);

        verify(authenticationManager)
                .authenticate(authenticationCaptor.capture());

        Authentication capturedAuthentication =
                authenticationCaptor.getValue();

        assertEquals(
                request.email(),
                capturedAuthentication.getPrincipal()
        );

        assertEquals(
                request.password(),
                capturedAuthentication.getCredentials()
        );

        verify(jwtService).generateTokenForNewUser(user);
    }
}