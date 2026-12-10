package com.rota.facil.users.business.useCases.admin;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.messaging.send.DriverCreatedEventSend;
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
class CreateDriverUseCaseTest {
@Mock ValidateCpfHelper cpf;
@Mock ValidateEmailHelper email;
@Mock UserRepository repo;
@Mock UserMapper mapper;
@Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;
@Mock private DriverCreatedEventSend driverCreatedEventSend;
@Mock FetchPrefectureByIdHelper prefecture;
@Mock PasswordEncoder encoder;
@InjectMocks CreateDriverUseCase useCase;
@Test @DisplayName("Cria motorista e publica eventos") void success(){
 var admin=UsersFixture.user(Role.ADMIN);var r=UserWriteFixture.createRequest();var driver=UserWriteFixture.driver(r);
 when(prefecture.execute(admin.getPrefecture().getId())).thenReturn(admin.getPrefecture());
 when(mapper.map(r)).thenReturn(driver);when(encoder.encode(anyString())).thenReturn("encoded-test");
 when(repo.save(driver)).thenReturn(driver);when(mapper.map(driver)).thenAnswer(i->UsersFixture.response(driver));
 var result=useCase.execute(admin,r);
 assertEquals(r.name(),result.name());assertEquals(r.email(),result.email());assertEquals(r.cpf(),result.cpf());assertEquals(Role.DRIVER,result.role());assertEquals("encoded-test",driver.getPassword());assertSame(admin.getPrefecture(),driver.getPrefecture());
 verify(email).execute(r.email());verify(cpf).execute(r.cpf());verify(repo).save(driver);
 var captor=ArgumentCaptor.forClass(DriverCreatedEvent.class);verify(driverCreatedEventSend).execute(captor.capture());assertEquals(r.email(),captor.getValue().email());assertEquals(r.name(),captor.getValue().name());verify(encoder).encode(captor.getValue().password());verify(auditEventRequestedEventSend).execute(any(AuditEventRequestedEvent.class));
}
@Test @DisplayName("Rejeita email duplicado") void error(){var admin=UsersFixture.user(Role.ADMIN);var r=UserWriteFixture.createRequest();doThrow(new EmailAlreadyExistsException()).when(email).execute(r.email());assertThrows(EmailAlreadyExistsException.class,()->useCase.execute(admin,r));verifyNoInteractions(cpf,prefecture,repo,mapper,encoder,auditEventRequestedEventSend, driverCreatedEventSend);}

}