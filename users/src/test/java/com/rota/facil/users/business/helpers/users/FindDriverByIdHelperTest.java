package com.rota.facil.users.business.helpers.users;
import com.rota.facil.users.domain.*;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.users.persistence.mappers.UserMapper;
import com.rota.facil.users.http.dto.response.users.UserResponse;
import com.rota.facil.users.http.exceptions.*;
import com.rota.facil.users.business.helpers.users.*;
import com.rota.facil.users.fixture.UsersFixture;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.domain.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FindDriverByIdHelperTest {
 @Mock private UserRepository repository;
 @InjectMocks private FindDriverByIdHelper target;
 @Test @DisplayName("Deve executar com sucesso")
 void success() {
  var u = UsersFixture.user(Role.DRIVER);
  when(repository.findDriverByIdAndPrefectureIdActive(u.getId(), u.getPrefecture().getId())).thenReturn(Optional.of(u));
  var result = target.execute(u.getId(), u.getPrefecture().getId());
  assertEquals(u.getId(), result.getId());
  assertEquals(u.getName(), result.getName());
  assertEquals(u.getEmail(), result.getEmail());
  verify(repository).findDriverByIdAndPrefectureIdActive(u.getId(), u.getPrefecture().getId());
 }
 @Test @DisplayName("Deve tratar falha da operacao")
 void failure() {
  var u = UsersFixture.user(Role.DRIVER);
  when(repository.findDriverByIdAndPrefectureIdActive(u.getId(), u.getPrefecture().getId())).thenReturn(Optional.empty());
  assertThrows(UserNotFoundExceptions.class, () -> target.execute(u.getId(), u.getPrefecture().getId()));
  verify(repository).findDriverByIdAndPrefectureIdActive(u.getId(), u.getPrefecture().getId());
 }

}
