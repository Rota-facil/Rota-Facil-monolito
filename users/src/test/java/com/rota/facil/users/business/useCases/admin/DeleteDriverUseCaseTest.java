package com.rota.facil.users.business.useCases.admin;

import com.rota.facil.messaging.send.UserAccountStatusChangedEventSend;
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
class DeleteDriverUseCaseTest {
@Mock FindDriverByIdHelper finder;
@Mock UserRepository repo;
@Mock private UserAccountStatusChangedEventSend userAccountStatusChangedEventSend;
@InjectMocks DeleteDriverUseCase useCase;
@Test @DisplayName("Desativa motorista e publica evento") void success(){var admin=UsersFixture.user(Role.ADMIN);var driver=UsersFixture.user(Role.DRIVER);when(finder.execute(driver.getId(),admin.getPrefecture().getId())).thenReturn(driver);useCase.execute(driver.getId(),admin);assertFalse(driver.getActive());verify(repo).save(driver);var c=ArgumentCaptor.forClass(UserAccountStatusChangedEvent.class);verify(userAccountStatusChangedEventSend).execute(c.capture());assertEquals(driver.getId(),c.getValue().resourceId());assertEquals(false,c.getValue().afterData().get("active"));assertEquals(true,c.getValue().beforeData().get("active"));}
@Test @DisplayName("Motorista inexistente") void error(){var admin=UsersFixture.user(Role.ADMIN);var driver=UsersFixture.user(Role.DRIVER);when(finder.execute(driver.getId(),admin.getPrefecture().getId())).thenThrow(new UserNotFoundExceptions());assertThrows(UserNotFoundExceptions.class,()->useCase.execute(driver.getId(),admin));verifyNoInteractions(repo,userAccountStatusChangedEventSend);}

}