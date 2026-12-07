package com.rota.facil.security.fixture;

import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;

import java.util.UUID;

public final class UserFixture {

    private UserFixture() {
    }

    public static UserEntity validUser() {
        return UserEntity.builder()
                .id(UUID.randomUUID())
                .name("Usuario Teste")
                .email("usuario@example.com")
                .password("senha-ficticia")
                .role(Role.STUDENT)
                .active(true)
                .build();
    }
}