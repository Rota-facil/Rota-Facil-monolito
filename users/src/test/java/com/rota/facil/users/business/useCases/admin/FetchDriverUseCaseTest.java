package com.rota.facil.users.business.useCases.admin;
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
class FetchDriverUseCaseTest {
 @Mock private FindDriverByIdHelper helper;
 @Mock private UserMapper mapper;
 @InjectMocks private FetchDriverUseCase target;
 @Test @DisplayName("Deve executar com sucesso")
 void success() {
  var u = UsersFixture.user(Role.DRIVER);
  var admin = UsersFixture.user(Role.ADMIN);
  when(helper.execute(u.getId(), admin.getPrefecture().getId())).thenReturn(u);
  when(mapper.map(u)).thenReturn(UsersFixture.response(u));
  var result = target.execute(u.getId(), admin);
  assertEquals(u.getId(), result.id());
  assertEquals(u.getName(), result.name());
  assertEquals(u.getEmail(), result.email());
  verify(helper).execute(u.getId(), admin.getPrefecture().getId());
  verify(mapper).map(u);
 }
 @Test @DisplayName("Deve tratar falha da operacao")
 void failure() {
  var u = UsersFixture.user(Role.DRIVER);
  var admin = UsersFixture.user(Role.ADMIN);
  when(helper.execute(u.getId(), admin.getPrefecture().getId())).thenThrow(new UserNotFoundExceptions());
  assertThrows(UserNotFoundExceptions.class, () -> target.execute(u.getId(), admin));
  verifyNoInteractions(mapper);
 }

}
