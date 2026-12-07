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
class ValidateCpfHelperTest {
 @Mock private UserRepository repository;
 @InjectMocks private ValidateCpfHelper target;
 @Test @DisplayName("Deve executar com sucesso")
 void success() {
  var u = UsersFixture.user(Role.DRIVER);
  when(repository.findByCpfAndActive(u.getCpf())).thenReturn(Optional.empty());
  assertDoesNotThrow(() -> target.execute(u.getCpf()));
  verify(repository).findByCpfAndActive(u.getCpf());
 }
 @Test @DisplayName("Deve tratar falha da operacao")
 void failure() {
  var u = UsersFixture.user(Role.DRIVER);
  when(repository.findByCpfAndActive(u.getCpf())).thenReturn(Optional.of(u));
  assertThrows(CpfAlreadyExistsException.class, () -> target.execute(u.getCpf()));
  verify(repository).findByCpfAndActive(u.getCpf());
 }

}
