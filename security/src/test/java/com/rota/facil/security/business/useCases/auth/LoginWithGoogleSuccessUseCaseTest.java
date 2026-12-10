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
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import java.security.KeyPairGenerator;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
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
        token.setAccessToken("renewed-token");
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(jwtService.generateTokenForNewUser(user)).thenReturn(token);
        useCase.onAuthenticationSuccess(request, response, authentication);
        verify(jwtService).generateTokenForNewUser(user);
        verifyNoInteractions(findUserTokenByUserIdHelper, userTokenRepository, tokenCompleteGoogleLoginRepository);
        verify(response).sendRedirect("https://app.example.com/oauth2/callback?token=renewed-token");
    }

    @Test
    @DisplayName("Deve recriar tokens e redirecionar estudante ao entrar pelo Google após logout")
    void shouldAllowGoogleLoginAfterLogout() throws Exception {
        var user = UserFixture.validUser();
        user.setPrefecture(AccountFixture.prefecture());
        user.setCpf("12345678909");
        var originalToken = LoginFixture.userToken(user);
        originalToken.setId(UUID.randomUUID());
        var storedToken = new AtomicReference<>(originalToken);

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(userTokenRepository.findByUserId(user.getId()))
                .thenAnswer(invocation -> Optional.ofNullable(storedToken.get()));
        when(userTokenRepository.save(any(UserTokenEntity.class))).thenAnswer(invocation -> {
            UserTokenEntity saved = invocation.getArgument(0);
            if (saved.getId() == null) saved.setId(UUID.randomUUID());
            storedToken.set(saved);
            return saved;
        });
        doAnswer(invocation -> {
            storedToken.set(null);
            return null;
        }).when(userTokenRepository).deleteByUserId(user.getId());

        var keyGenerator = KeyPairGenerator.getInstance("RSA");
        keyGenerator.initialize(2048);
        var keys = keyGenerator.generateKeyPair();
        var realJwtService = new JWTService(keys.getPublic(), keys.getPrivate(),
                userTokenRepository, new FindUserTokenByAccessTokenHelper(userTokenRepository));
        var handler = new LoginWithGoogleSuccessUseCase(
                new FindUserTokenByUserIdHelper(userTokenRepository), userRepository,
                userTokenRepository, tokenCompleteGoogleLoginRepository, realJwtService);
        ReflectionTestUtils.setField(handler, "APP_BASE_URL", "https://app.example.com");
        var authentication = GoogleLoginFixture.authentication(user, "google-student");

        var firstResponse = new MockHttpServletResponse();
        handler.onAuthenticationSuccess(new MockHttpServletRequest(), firstResponse, authentication);
        assertSame(originalToken, storedToken.get());
        assertEquals("https://app.example.com/oauth2/callback?token=" + storedToken.get().getAccessToken(),
                firstResponse.getRedirectedUrl());

        new LogoutUseCase(userTokenRepository).execute(user);
        assertNull(storedToken.get());

        var secondResponse = new MockHttpServletResponse();
        handler.onAuthenticationSuccess(new MockHttpServletRequest(), secondResponse, authentication);

        var recreated = storedToken.get();
        assertNotNull(recreated);
        assertNotSame(originalToken, recreated);
        assertSame(user, recreated.getUser());
        assertNotNull(recreated.getAccessToken());
        assertNotNull(recreated.getRefreshToken());
        assertEquals(user.getEmail(), realJwtService.extractEmail(recreated.getAccessToken()));
        assertEquals(user.getEmail(), realJwtService.extractEmail(recreated.getRefreshToken()));
        assertEquals("https://app.example.com/oauth2/callback?token=" + recreated.getAccessToken(),
                secondResponse.getRedirectedUrl());
        verify(userTokenRepository, times(2)).findByUserId(user.getId());
        verify(userTokenRepository, times(2)).save(any(UserTokenEntity.class));
        verify(userTokenRepository).deleteByUserId(user.getId());
        verifyNoInteractions(tokenCompleteGoogleLoginRepository);
    }

    @AfterEach void clearSecurityContext() {
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
    }

    @Test void shouldConvertGoogleAccountToMunicipalSessionBeforeResumingAuthorization() throws Exception {
        var user = UserFixture.validUser();
        user.setRole(Role.ADMIN);
        user.setPrefecture(AccountFixture.prefecture());
        when(userRepository.findByEmailAndActiveTrue(user.getEmail())).thenReturn(Optional.of(user));
        var authorization = new MockHttpServletRequest("GET", "/oauth2/authorize");
        authorization.setQueryString("client_id=chatgpt&state=test-state&code_challenge=test-challenge");
        new org.springframework.security.web.savedrequest.HttpSessionRequestCache().saveRequest(authorization, new MockHttpServletResponse());
        var callback = new MockHttpServletRequest("GET", "/login/oauth2/code/google-prefecture");
        callback.setSession(authorization.getSession());
        var result = new MockHttpServletResponse();
        useCase.onAuthenticationSuccess(callback, result, GoogleLoginFixture.authentication(user, "google-prefecture"));
        assertTrue(result.getRedirectedUrl().contains("/oauth2/authorize?"));
        assertTrue(result.getRedirectedUrl().contains("state=test-state"));
        assertTrue(result.getRedirectedUrl().contains("code_challenge=test-challenge"));
        var stored = (org.springframework.security.core.context.SecurityContext) callback.getSession().getAttribute(
                org.springframework.security.web.context.HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
        assertEquals(user.getId().toString(), stored.getAuthentication().getPrincipal());
        assertEquals(user.getPrefecture().getId().toString(), stored.getAuthentication().getDetails());
        assertTrue(stored.getAuthentication().getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_ADMIN")));
        verifyNoInteractions(jwtService, findUserTokenByUserIdHelper, userTokenRepository);
    }

    @Test void shouldShowLoginFeedbackForIneligibleGoogleAccount() throws Exception {
        var user = UserFixture.validUser();
        user.setPrefecture(AccountFixture.prefecture());
        when(userRepository.findByEmailAndActiveTrue(user.getEmail())).thenReturn(Optional.of(user));
        var authorization = new MockHttpServletRequest("GET", "/oauth2/authorize");
        new org.springframework.security.web.savedrequest.HttpSessionRequestCache().saveRequest(authorization, new MockHttpServletResponse());
        var callback = new MockHttpServletRequest();
        callback.setSession(authorization.getSession());
        var result = new MockHttpServletResponse();
        useCase.onAuthenticationSuccess(callback, result, GoogleLoginFixture.authentication(user, "google-prefecture"));
        assertEquals("/oauth2/connect/login?ineligible", result.getRedirectedUrl());
        assertNull(org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(jwtService, userTokenRepository);
    }

}
