package com.rota.facil.users.business.useCases.admin;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.users.domain.*;
import com.rota.facil.users.fixture.*;
import com.rota.facil.users.business.helpers.users.*;
import com.rota.facil.users.http.exceptions.*;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.users.persistence.mappers.UserMapper;
import com.rota.facil.prefectures.business.helpers.FetchPrefectureByIdHelper;
import com.rota.facil.users.domain.intermodule.ports.journey.VerifyUserInSomeStartedTripPort;
import com.rota.facil.messaging.events.internal.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateDriverUseCaseTest {
@Mock ValidateCpfHelper cpf;
@Mock ValidateEmailHelper email;
@Mock UserRepository repo;
@Mock UserMapper mapper;
@Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;
@Mock FindDriverByIdHelper finder;
@InjectMocks UpdateDriverUseCase useCase;
@Test @DisplayName("Atualiza dados e publica auditoria") void success(){var admin=UsersFixture.user(Role.ADMIN);var user=UsersFixture.user(Role.DRIVER);var r=UserWriteFixture.updateRequest();when(finder.execute(user.getId(),admin.getPrefecture().getId())).thenReturn(user);when(mapper.map(r)).thenReturn(UserWriteFixture.data(r));when(repo.save(user)).thenReturn(user);when(mapper.map(user)).thenAnswer(i->UsersFixture.response(user));var result=useCase.execute(user.getId(),r,admin);assertEquals(r.name(),user.getName());assertEquals(r.email(),user.getEmail());assertEquals(r.cpf(),user.getCpf());assertEquals(r.name(),result.name());assertEquals(r.email(),result.email());assertEquals(r.cpf(),result.cpf());verify(email).execute(r.email());verify(cpf).execute(r.cpf());verify(repo).save(user);verify(auditEventRequestedEventSend).execute(any(AuditEventRequestedEvent.class));}
@Test @DisplayName("Rejeita CPF duplicado sem persistir") void error(){var admin=UsersFixture.user(Role.ADMIN);var user=UsersFixture.user(Role.DRIVER);var r=UserWriteFixture.updateRequest();when(finder.execute(user.getId(),admin.getPrefecture().getId())).thenReturn(user);when(mapper.map(r)).thenReturn(UserWriteFixture.data(r));var old=user.getCpf();doThrow(new CpfAlreadyExistsException()).when(cpf).execute(r.cpf());assertThrows(CpfAlreadyExistsException.class,()->useCase.execute(user.getId(),r,admin));assertEquals(old,user.getCpf());verifyNoInteractions(repo,auditEventRequestedEventSend);}

}