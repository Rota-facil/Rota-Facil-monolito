package com.rota.facil.users.fixture;
import com.rota.facil.users.domain.*;
import com.rota.facil.users.http.dto.request.users.*;
import com.rota.facil.users.persistence.entities.UserEntity;
public final class UserWriteFixture {
 private UserWriteFixture() {}
 public static CreateDriverRequest createRequest(){return new CreateDriverRequest("Motorista Teste","driver@example.com","98765432100");}
 public static UpdateAccountRequest updateRequest(){return new UpdateAccountRequest("Nome Atualizado","novo@example.com","98765432100");}
 public static UpdateUserData data(UpdateAccountRequest r){return new UpdateUserData(r.name(),r.email(),r.cpf());}
 public static UpdateUserData partial(){return new UpdateUserData("Novo Nome",null,null);}
 public static UserEntity driver(CreateDriverRequest r){var u=UsersFixture.user(Role.DRIVER);u.setName(r.name());u.setEmail(r.email());u.setCpf(r.cpf());return u;}
}
