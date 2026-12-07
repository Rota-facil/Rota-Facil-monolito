package com.rota.facil.security.fixture;

import com.rota.facil.messaging.events.internal.CreateDefaultAdminUserEvent;
import com.rota.facil.users.persistence.entities.UserEntity;
public final class AdminEventFixture {
 private AdminEventFixture() {}
 public static CreateDefaultAdminUserEvent event(UserEntity user){return new CreateDefaultAdminUserEvent(user.getPrefecture().getId(),user.getPrefecture().getName(),user.getName(),user.getEmail(),user.getCpf(),user.getPassword());}
}
