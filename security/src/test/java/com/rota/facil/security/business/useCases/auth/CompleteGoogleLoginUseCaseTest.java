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
import com.rota.facil.prefectures.persistence.repositories.PrefectureRepository;
import com.rota.facil.prefectures.http.exceptions.PrefectureNotFoundExceptions;
import java.time.LocalDateTime;
import java.util.Optional;
@ExtendWith(MockitoExtension.class)
class CompleteGoogleLoginUseCaseTest {
    @Mock private JWTService jwtService;
    @Mock private UserRepository userRepository;
    @Mock private UserTokenRepository userTokenRepository;
    @Mock private PrefectureRepository prefectureRepository;
    @Mock private TokenCompleteGoogleLoginRepository tokenCompleteGoogleLoginRepository;
    @InjectMocks private CompleteGoogleLoginUseCase useCase;
    @Test @DisplayName("Deve completar login Google")
    void shouldCompleteLogin() {
        var prefecture = AccountFixture.prefecture();
        var request = GoogleLoginFixture.request(prefecture);
        var user = UserFixture.validUser();
        var pending = GoogleLoginFixture.pending(user, LocalDateTime.now());
        var token = LoginFixture.userToken(user);
        when(prefectureRepository.findById(request.prefectureId())).thenReturn(Optional.of(prefecture));
        when(tokenCompleteGoogleLoginRepository.findByPendingToken(pending.getPendingToken())).thenReturn(Optional.of(pending));
        when(userRepository.save(user)).thenReturn(user);
        when(jwtService.generateAccessToken(user)).thenReturn(token.getAccessToken());
        when(jwtService.generateRefreshToken(user)).thenReturn(token.getRefreshToken());
        when(userTokenRepository.save(any(UserTokenEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var response = useCase.execute(pending.getPendingToken(), request);
        assertEquals(request.cpf(), user.getCpf());
        assertEquals(request.prefectureId(), user.getPrefecture().getId());
        assertEquals(token.getAccessToken(), response.accessToken());
        assertEquals(token.getRefreshToken(), response.refreshToken());
        var captor = ArgumentCaptor.forClass(UserTokenEntity.class);
        verify(userTokenRepository).save(captor.capture());
        assertSame(user, captor.getValue().getUser());
        assertEquals(token.getAccessToken(), captor.getValue().getAccessToken());
        assertEquals(token.getRefreshToken(), captor.getValue().getRefreshToken());
        verify(tokenCompleteGoogleLoginRepository).delete(pending);
        verify(userRepository).save(user);
    }
    @Test @DisplayName("Deve rejeitar prefeitura inexistente")
    void shouldRejectMissingPrefecture() {
        var request = GoogleLoginFixture.request(AccountFixture.prefecture());
        var pending = GoogleLoginFixture.pending(UserFixture.validUser(), LocalDateTime.now());
        when(prefectureRepository.findById(request.prefectureId())).thenReturn(Optional.empty());
        assertThrows(PrefectureNotFoundExceptions.class, () -> useCase.execute(pending.getPendingToken(), request));
        verifyNoInteractions(tokenCompleteGoogleLoginRepository, userRepository, userTokenRepository, jwtService);
    }
    @Test @DisplayName("Deve rejeitar token inexistente")
    void shouldRejectMissingToken() {
        var prefecture = AccountFixture.prefecture();
        var request = GoogleLoginFixture.request(prefecture);
        var pending = GoogleLoginFixture.pending(UserFixture.validUser(), LocalDateTime.now());
        when(prefectureRepository.findById(request.prefectureId())).thenReturn(Optional.of(prefecture));
        when(tokenCompleteGoogleLoginRepository.findByPendingToken(pending.getPendingToken())).thenReturn(Optional.empty());
        assertThrows(TokenCompleteGoogleLoginNotFoundException.class, () -> useCase.execute(pending.getPendingToken(), request));
        verifyNoInteractions(userRepository, userTokenRepository, jwtService);
        verify(tokenCompleteGoogleLoginRepository, never()).delete(any());
    }
    @Test @DisplayName("Deve rejeitar token expirado")
    void shouldRejectExpiredToken() {
        var prefecture = AccountFixture.prefecture();
        var request = GoogleLoginFixture.request(prefecture);
        var pending = GoogleLoginFixture.pending(UserFixture.validUser(), LocalDateTime.now().minusMinutes(20));
        when(prefectureRepository.findById(request.prefectureId())).thenReturn(Optional.of(prefecture));
        when(tokenCompleteGoogleLoginRepository.findByPendingToken(pending.getPendingToken())).thenReturn(Optional.of(pending));
        assertThrows(TimeForAccessCodeCompleteGooglehasExpiredException.class, () -> useCase.execute(pending.getPendingToken(), request));
        verifyNoInteractions(userRepository, userTokenRepository, jwtService);
        verify(tokenCompleteGoogleLoginRepository, never()).delete(any());
    }
}
