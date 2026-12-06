package com.rota.facil.security.business.useCases.auth;

import com.rota.facil.security.fixture.LoginFixture;
import com.rota.facil.security.http.dto.request.user.AuthLoginRequest;
import com.rota.facil.security.http.dto.response.token.TokenResponse;
import com.rota.facil.security.persistence.entities.UserTokenEntity;
import com.rota.facil.security.service.JWTService;
import com.rota.facil.users.persistence.entities.UserEntity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

    @Test
    @DisplayName("Deve realizar login com sucesso")
    void shouldLoginSuccessfully() {

        // Arrange
        AuthLoginRequest request = LoginFixture.validRequest();

        Authentication authenticationResult =
                LoginFixture.authenticationResult(user);

        UserTokenEntity userToken =
                LoginFixture.userToken(user);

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

    @Test
    @DisplayName("Deve rejeitar login com credenciais inválidas")
    void shouldRejectLoginWithInvalidCredentials() {

        // Arrange
        AuthLoginRequest request = LoginFixture.invalidRequest();

        when(authenticationManager.authenticate(
                any(Authentication.class)
        )).thenThrow(
                new BadCredentialsException("Credenciais inválidas")
        );

        // Act
        BadCredentialsException exception = assertThrows(
                BadCredentialsException.class,
                () -> loginUseCase.execute(request)
        );

        // Assert
        assertEquals(
                "Credenciais inválidas",
                exception.getMessage()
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

        verifyNoInteractions(jwtService);
    }
}