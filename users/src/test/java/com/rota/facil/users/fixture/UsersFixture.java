package com.rota.facil.users.fixture;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.http.dto.response.users.UserResponse;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import java.util.UUID;
public final class UsersFixture {
 private UsersFixture() {}
 public static UserEntity user(Role role) {
 return UserEntity.builder().id(UUID.randomUUID()).name("Usuario Teste").email("teste@example.com").cpf("12345678900").role(role).prefecture(PrefectureEntity.builder().id(UUID.randomUUID()).name("Prefeitura Teste").build()).build();
 }
 public static UserResponse response(UserEntity u) {
 return new UserResponse(u.getId(),null,u.getName(),u.getEmail(),u.getCpf(),u.getStatus().name(),u.getActive(),u.getTrips(),u.getCompletedTrips(),u.getScore(),u.getRole(),u.getCreatedAt());
 }
}
