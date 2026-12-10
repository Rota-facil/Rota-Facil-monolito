package com.rota.facil.security.business.useCases.auth;

import com.rota.facil.messaging.send.UserCreatedEventSend;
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
import com.rota.facil.prefectures.business.helpers.FetchPrefectureByIdHelper;
import com.rota.facil.messaging.events.internal.UserCreatedEvent;
import org.springframework.security.crypto.password.PasswordEncoder;
@ExtendWith(MockitoExtension.class)
class CreateAccountUseCaseTest {
    @Mock private FetchPrefectureByIdHelper fetchPrefectureByIdHelper;
    @Mock private ValidationCreateAccountHelper validationCreateAccountHelper;
    @Mock private UserRepository userRepository;
    @Mock private JWTService jwtService;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserCreatedEventSend userCreatedEventSend;
    @InjectMocks private CreateAccountUseCase useCase;

    @Test @DisplayName("Deve criar conta com sucesso")
    void shouldCreateAccount() {
        var prefecture = AccountFixture.prefecture();
        var request = AccountFixture.request(prefecture);
        var saved = UserFixture.validUser();
        saved.setName(request.name()); saved.setEmail(request.email());
        var token = LoginFixture.userToken(saved);
        when(fetchPrefectureByIdHelper.execute(request.prefectureId())).thenReturn(prefecture);
        when(passwordEncoder.encode(request.password())).thenReturn("encoded-password");
        when(userRepository.save(any(UserEntity.class))).thenReturn(saved);
        when(jwtService.generateTokenForNewUser(saved)).thenReturn(token);
        var response = useCase.execute(request);
        assertEquals(token.getAccessToken(), response.accessToken());
        assertEquals(token.getRefreshToken(), response.refreshToken());
        var captor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(captor.capture());
        var actual = captor.getValue();
        assertEquals(request.name(), actual.getName());
        assertEquals(request.email(), actual.getEmail());
        assertEquals(request.cpf(), actual.getCpf());
        assertSame(prefecture, actual.getPrefecture());
        assertEquals("encoded-password", actual.getPassword());
        assertEquals(Role.STUDENT, actual.getRole());
        verify(validationCreateAccountHelper).execute(request.cpf(), request.email());
        verify(userCreatedEventSend).execute(new UserCreatedEvent(saved.getName(), saved.getEmail(), prefecture.getName()));
        verify(jwtService).generateTokenForNewUser(saved);
    }
    @Test @DisplayName("Deve rejeitar cadastro com CPF duplicado")
    void shouldRejectDuplicateCpf() {
        var prefecture = AccountFixture.prefecture();
        var request = AccountFixture.request(prefecture);
        when(fetchPrefectureByIdHelper.execute(request.prefectureId())).thenReturn(prefecture);
        doThrow(new CpfAlreadyExistsExceptions()).when(validationCreateAccountHelper).execute(request.cpf(), request.email());
        assertThrows(CpfAlreadyExistsExceptions.class, () -> useCase.execute(request));
        verifyNoInteractions(userRepository, jwtService, passwordEncoder, userCreatedEventSend);
    }
}
