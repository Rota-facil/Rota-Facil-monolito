package com.rota.facil.users.persistence.entities;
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
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class UserEntityTest {
@Test @DisplayName("Atualiza somente campos informados") void partial(){var u=UsersFixture.user(Role.STUDENT);var email=u.getEmail();var cpf=u.getCpf();var data=UserWriteFixture.partial();u.update(data);assertEquals(data.name(),u.getName());assertEquals(email,u.getEmail());assertEquals(cpf,u.getCpf());}
@Test @DisplayName("Motorista alterna status") void driver(){var u=UsersFixture.user(Role.DRIVER);assertTrue(u.isDriver());assertTrue(u.isNotStudent());u.moveToOnRoute();assertEquals(UserStatus.ON_ROUTE,u.getStatus());u.moveToAvailable();assertEquals(UserStatus.AVAILABLE,u.getStatus());}
@Test @DisplayName("Estudante nao muda status de motorista") void student(){var u=UsersFixture.user(Role.STUDENT);assertTrue(u.isStudent());assertTrue(u.isNotDriver());u.moveToOnRoute();assertEquals(UserStatus.AVAILABLE,u.getStatus());}
@Test @DisplayName("Incrementa contadores independentemente") void counters(){var u=UsersFixture.user(Role.DRIVER);u.increaseTrips();u.increaseCompletedTrips();u.increaseTrips();assertEquals(2L,u.getTrips());assertEquals(1L,u.getCompletedTrips());}
@Test @DisplayName("Desativa conta") void deactivate(){var u=UsersFixture.user(Role.STUDENT);assertTrue(u.getActive());u.deactivate();assertFalse(u.getActive());}
@Test @DisplayName("Identidade depende do ID") void identity(){var a=UsersFixture.user(Role.STUDENT);var b=UsersFixture.user(Role.STUDENT);assertNotEquals(a,b);b.setId(a.getId());assertEquals(a,b);assertEquals(a.hashCode(),b.hashCode());}
}