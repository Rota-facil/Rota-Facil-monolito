package com.rota.facil.users.business.useCases.admin;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.users.business.helpers.users.FindDriverByIdHelper;
import com.rota.facil.users.http.dto.response.users.UserResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.mappers.UserMapper;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class FetchDriverUseCase {
    private final FindDriverByIdHelper findDriverByIdHelper;
    private final UserMapper userMapper;

    public UserResponse execute(UUID driverId, UserEntity currentUser) {
        return userMapper.map(findDriverByIdHelper.execute(
                driverId,
                currentUser.getPrefecture().getId()
        ));
    }
}
