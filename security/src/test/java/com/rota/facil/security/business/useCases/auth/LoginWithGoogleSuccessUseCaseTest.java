package com.rota.facil.security.business.useCases.auth;
import com.rota.facil.security.fixture.*;
import com.rota.facil.security.business.helpers.*;
import com.rota.facil.security.persistence.entities.*;
import com.rota.facil.security.persistence.repositories.*;
import com.rota.facil.security.http.exceptions.*;
import com.rota.facil.security.service.JWTService;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.users.domain.Role;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Optional;
@ExtendWith(MockitoExtension.class)
class LoginWithGoogleSuccessUseCaseTest {
    @Mock private FindUserTokenByUserIdHelper findUserTokenByUserIdHelper;
    @Mock private UserRepository userRepository;
    @Mock private UserTokenRepository userTokenRepository;
    @Mock private TokenCompleteGoogleLoginRepository tokenCompleteGoogleLoginRepository;
    @Mock private JWTService jwtService;
    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @InjectMocks private LoginWithGoogleSuccessUseCase useCase;
    @Test @DisplayName("Deve redirecionar administrador autenticado")
    void shouldRedirectAdmin() throws Exception {
        ReflectionTestUtils.setField(useCase, "WEB_BASE_URL", "https://web.example.com");
        var user = UserFixture.validUser();
        user.setRole(Role.ADMIN);
        var authentication = GoogleLoginFixture.authentication(user, "google-prefecture");
        var token = LoginFixture.userToken(user);
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(findUserTokenByUserIdHelper.execute(user.getId())).thenReturn(token);
        when(jwtService.generateAccessToken(user)).thenReturn("renewed-admin-token");
        useCase.onAuthenticationSuccess(request, response, authentication);
        verify(response).setContentType("application/json");
        assertEquals("renewed-admin-token", token.getAccessToken());
        verify(findUserTokenByUserIdHelper).execute(user.getId());
        verify(userTokenRepository).save(token);
        verify(response).sendRedirect("https://web.example.com/oauth2/callback?token=renewed-admin-token");
    }
    @Test @DisplayName("Deve rejeitar acesso de estudante ao portal administrativo")
    void shouldRejectNonAdmin() throws Exception {
        ReflectionTestUtils.setField(useCase, "WEB_BASE_URL", "https://web.example.com");
        var user = UserFixture.validUser();
        var authentication = GoogleLoginFixture.authentication(user, "google-prefecture");
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        useCase.onAuthenticationSuccess(request, response, authentication);
        verify(response).sendRedirect("https://web.example.com/login");
        verifyNoInteractions(jwtService, userTokenRepository, tokenCompleteGoogleLoginRepository, findUserTokenByUserIdHelper);
    }
    @Test @DisplayName("Deve renovar token de estudante com cadastro completo")
    void shouldRedirectRegisteredStudent() throws Exception {
        ReflectionTestUtils.setField(useCase, "APP_BASE_URL", "https://app.example.com");
        var user = UserFixture.validUser();
        user.setPrefecture(AccountFixture.prefecture());
        user.setCpf("12345678909");
        var authentication = GoogleLoginFixture.authentication(user, "google-student");
        var token = LoginFixture.userToken(user);
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(findUserTokenByUserIdHelper.execute(user.getId())).thenReturn(token);
        when(jwtService.generateAccessToken(user)).thenReturn("renewed-token");
        useCase.onAuthenticationSuccess(request, response, authentication);
        assertEquals("renewed-token", token.getAccessToken());
        verify(userTokenRepository).save(token);
        verify(response).sendRedirect("https://app.example.com/oauth2/callback?token=renewed-token");
    }
}
