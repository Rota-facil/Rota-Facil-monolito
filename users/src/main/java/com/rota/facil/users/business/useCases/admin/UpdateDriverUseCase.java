package com.rota.facil.users.business.useCases.admin;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.annotations.UseCase;
import com.rota.facil.users.business.helpers.users.FindDriverByIdHelper;
import com.rota.facil.users.business.helpers.users.ValidateCpfHelper;
import com.rota.facil.users.business.helpers.users.ValidateEmailHelper;
import com.rota.facil.users.domain.UpdateUserData;
import com.rota.facil.users.http.dto.request.users.UpdateAccountRequest;
import com.rota.facil.users.http.dto.response.users.UserResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.mappers.UserMapper;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class UpdateDriverUseCase {
    private final FindDriverByIdHelper findDriverByIdHelper;
    private final ValidateCpfHelper validateCpfHelper;
    private final ValidateEmailHelper validateEmailHelper;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

    @Transactional
    public UserResponse execute(
            UUID driverId,
            UpdateAccountRequest request,
            UserEntity currentUser
    ) {
        UserEntity driver = findDriverByIdHelper.execute(
                driverId,
                currentUser.getPrefecture().getId()
        );
        UpdateUserData data = userMapper.map(request);

        if (data.email() != null && !data.email().equals(driver.getEmail())) {
            validateEmailHelper.execute(data.email());
        }
        if (data.cpf() != null && !data.cpf().equals(driver.getCpf())) {
            validateCpfHelper.execute(data.cpf());
        }

        driver.update(data);
        UserEntity saved = userRepository.save(driver);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "UPDATE", "USER", saved.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                "Motorista atualizado", java.util.Map.of(), java.util.Map.of(), java.util.List.of()
        ));
        return userMapper.map(saved);
    }
}
