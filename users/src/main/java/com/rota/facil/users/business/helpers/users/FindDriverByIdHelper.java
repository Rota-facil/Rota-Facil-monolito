package com.rota.facil.users.business.helpers.users;

import com.rota.facil.users.http.exceptions.UserNotFoundExceptions;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FindDriverByIdHelper {
    private final UserRepository userRepository;

    public UserEntity execute(UUID driverId, UUID prefectureId) {
        return userRepository.findDriverByIdAndPrefectureIdActive(driverId, prefectureId)
                .orElseThrow(UserNotFoundExceptions::new);
    }
}
