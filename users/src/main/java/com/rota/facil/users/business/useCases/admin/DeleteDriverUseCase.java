package com.rota.facil.users.business.useCases.admin;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.UserAccountStatusChangedEventSend;
import com.rota.facil.annotations.UseCase;
import com.rota.facil.messaging.events.internal.UserAccountStatusChangedEvent;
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
    private final UserAccountStatusChangedEventSend userAccountStatusChangedEventSend;

    @Transactional
    public void execute(UUID driverId, UserEntity currentUser) {
        UserEntity driver = findDriverByIdHelper.execute(
                driverId,
                currentUser.getPrefecture().getId()
        );
        boolean activeBefore = driver.getActive();
        driver.deactivate();
        userRepository.save(driver);

        userAccountStatusChangedEventSend.execute(new UserAccountStatusChangedEvent(
                driver.getId(),
                currentUser.getId(),
                currentUser.getName(),
                currentUser.getEmail(),
                currentUser.getRole().name(),
                currentUser.getPrefecture().getId(),
                true,
                AuditDetails.action(currentUser.getName(), "desativou a conta do motorista", driver.getName(), driver.getId()),
                java.util.Map.of("active", activeBefore),
                java.util.Map.of("active", false),
                java.util.List.of("active")
        ));
    }
}
