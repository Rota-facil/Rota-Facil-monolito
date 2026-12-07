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
class ListDriversUseCaseTest {
 @Mock private UserRepository repository;
 @Mock private UserMapper mapper;
 @InjectMocks private ListDriversUseCase target;
 @Test @DisplayName("Deve executar com sucesso")
 void success() {
  var admin = UsersFixture.user(Role.ADMIN);
  var u = UsersFixture.user(Role.DRIVER);
  when(repository.findAllActiveDriversByPrefectureId(admin.getPrefecture().getId())).thenReturn(List.of(u));
  when(mapper.map(u)).thenReturn(UsersFixture.response(u));
  var result = target.execute(admin);
  var values = result;
  assertEquals(1, values.size());
  assertEquals(u.getId(), values.get(0).id());
  assertEquals(u.getEmail(), values.get(0).email());
  assertEquals(u.getName(), values.get(0).name());
  verify(mapper).map(u);
 }
 @Test @DisplayName("Deve tratar falha da operacao")
 void failure() {
  var admin = UsersFixture.user(Role.ADMIN);
  when(repository.findAllActiveDriversByPrefectureId(admin.getPrefecture().getId())).thenThrow(new DataAccessResourceFailureException("Falha simulada"));
  assertThrows(DataAccessResourceFailureException.class, () -> target.execute(admin));
  verifyNoInteractions(mapper);
 }
 @Test @DisplayName("Deve retornar lista vazia")
 void empty() {
  var admin = UsersFixture.user(Role.ADMIN);
  when(repository.findAllActiveDriversByPrefectureId(admin.getPrefecture().getId())).thenReturn(List.of());
  assertTrue(target.execute(admin).isEmpty());
  verifyNoInteractions(mapper);
 }
}
