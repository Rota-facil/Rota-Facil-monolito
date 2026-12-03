package com.rota.facil.users.business.useCases.admin;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.users.business.helpers.users.FindDriverByIdHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class DeleteDriverUseCase {
    private final FindDriverByIdHelper findDriverByIdHelper;
    private final UserRepository userRepository;

    @Transactional
    public void execute(UUID driverId, UserEntity currentUser) {
        UserEntity driver = findDriverByIdHelper.execute(
                driverId,
                currentUser.getPrefecture().getId()
        );
        driver.deactivate();
        userRepository.save(driver);
    }
}
