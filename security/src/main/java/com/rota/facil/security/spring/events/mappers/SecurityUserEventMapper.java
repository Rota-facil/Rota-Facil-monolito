package com.rota.facil.security.spring.events.mappers;

import com.rota.facil.messaging.events.internal.CreateDefaultAdminUserEvent;
import com.rota.facil.users.persistence.entities.UserEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SecurityUserEventMapper {
    UserEntity map(CreateDefaultAdminUserEvent event);
}
