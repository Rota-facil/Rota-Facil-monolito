package com.rota.facil.users.business.helpers.users;

import com.rota.facil.users.domain.Role;
import com.rota.facil.users.http.exceptions.UserNotFoundExceptions;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FindDriverByNameHelper {
    private final UserRepository userRepository;

    public UserEntity execute(String name, UUID prefectureId) {
        return userRepository.findFirstByNameIgnoreCaseAndPrefectureIdAndActiveTrueAndRole(
                        name,
                        prefectureId,
                        Role.DRIVER
                )
                .orElseThrow(UserNotFoundExceptions::new);
    }
}
