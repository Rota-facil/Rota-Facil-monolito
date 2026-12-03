package com.rota.facil.users.business.useCases.admin;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.users.business.helpers.users.FindDriverByNameHelper;
import com.rota.facil.users.http.dto.response.users.UserResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.mappers.UserMapper;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class FetchDriverByNameUseCase {
    private final FindDriverByNameHelper findDriverByNameHelper;
    private final UserMapper userMapper;

    public UserResponse execute(String name, UserEntity currentUser) {
        return userMapper.map(findDriverByNameHelper.execute(
                name,
                currentUser.getPrefecture().getId()
        ));
    }
}
