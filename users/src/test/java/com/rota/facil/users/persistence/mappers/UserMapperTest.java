package com.rota.facil.users.persistence.mappers;
import com.rota.facil.users.fixture.*;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.http.dto.request.users.*;
import org.mapstruct.factory.Mappers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
class UserMapperTest {
 private final UserMapper mapper = Mappers.getMapper(UserMapper.class);
 @Test @DisplayName("Mapeia dados de criacao")
 void create(){
  var request = UserWriteFixture.createRequest();
  var result = mapper.map(request);
  assertEquals(request.name(), result.getName());
  assertEquals(request.email(), result.getEmail());
  assertEquals(request.cpf(), result.getCpf());
 }
 @Test @DisplayName("Mapeia dados de atualizacao")
 void update(){
  var request = UserWriteFixture.updateRequest();
  var result = mapper.map(request);
  assertEquals(request.name(), result.name());
  assertEquals(request.email(), result.email());
  assertEquals(request.cpf(), result.cpf());
 }
 @Test @DisplayName("Mapeia entidade para resposta")
 void response(){
  var user = UsersFixture.user(Role.DRIVER);
  var result = mapper.map(user);
  assertEquals(user.getId(), result.id());
  assertEquals(user.getName(), result.name());
  assertEquals(user.getEmail(), result.email());
  assertEquals(user.getCpf(), result.cpf());
  assertEquals(user.getRole(), result.role());
  assertEquals(user.getStatus().name(), result.status());
  assertEquals(user.getActive(), result.active());
 }
 @Test @DisplayName("Preserva entrada nula nos mapeamentos")
 void nullInput(){
  assertNull(mapper.map((UserEntity)null));
  assertNull(mapper.map((CreateDriverRequest)null));
  assertNull(mapper.map((UpdateAccountRequest)null));
 }
}
