package com.rota.facil.users.business.useCases.users;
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

@ExtendWith(MockitoExtension.class)
class ChangePrefectureUseCaseTest {
@Mock FetchPrefectureByIdHelper prefecture;
@Mock VerifyUserInSomeStartedTripPort trip;
@Mock UserMapper mapper;
@Mock UserRepository repo;
@InjectMocks ChangePrefectureUseCase useCase;
@Test @DisplayName("Troca prefeitura quando nao existe viagem ativa") void success(){var user=UsersFixture.user(Role.STUDENT);var target=UsersFixture.user(Role.ADMIN).getPrefecture();when(prefecture.execute(target.getId())).thenReturn(target);when(trip.execute(user.getId())).thenReturn(false);when(repo.save(user)).thenReturn(user);when(mapper.map(user)).thenAnswer(i->UsersFixture.response(user));var result=useCase.execute(target.getId(),user);assertSame(target,user.getPrefecture());assertEquals(user.getId(),result.id());assertEquals(user.getEmail(),result.email());verify(repo).save(user);verify(trip).execute(user.getId());}
@Test @DisplayName("Impede troca durante viagem") void error(){var user=UsersFixture.user(Role.STUDENT);var old=user.getPrefecture();var target=UsersFixture.user(Role.ADMIN).getPrefecture();when(prefecture.execute(target.getId())).thenReturn(target);when(trip.execute(user.getId())).thenReturn(true);assertThrows(NotAllowedToChangePrefectureException.class,()->useCase.execute(target.getId(),user));assertSame(old,user.getPrefecture());verifyNoInteractions(repo,mapper);}

}