package com.rota.facil.users.business.useCases.admin;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.messaging.send.DriverCreatedEventSend;
import com.rota.facil.annotations.UseCase;
import com.rota.facil.messaging.events.internal.DriverCreatedEvent;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.prefectures.business.helpers.FetchPrefectureByIdHelper;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.business.helpers.users.ValidateCpfHelper;
import com.rota.facil.users.business.helpers.users.ValidateEmailHelper;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.http.dto.request.users.CreateDriverRequest;
import com.rota.facil.users.http.dto.response.users.UserResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.mappers.UserMapper;
import com.rota.facil.users.persistence.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class CreateDriverUseCase {
    private final ValidateCpfHelper validateCpfHelper;
    private final ValidateEmailHelper validateEmailHelper;
    private final FetchPrefectureByIdHelper fetchPrefectureByIdHelper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;
    private final DriverCreatedEventSend driverCreatedEventSend;

    @Transactional
    public UserResponse execute(UserEntity currentUser, CreateDriverRequest createDriver) {
        this.validateEmailHelper.execute(createDriver.email());
        this.validateCpfHelper.execute(createDriver.cpf());

        PrefectureEntity prefectureFound = this.fetchPrefectureByIdHelper.execute(currentUser.getPrefecture().getId());

        UserEntity driverEntity = this.userMapper.map(createDriver);

        String driverPassword = "trocar_senha_" + UUID.randomUUID().toString().substring(0, 10);
        driverEntity.setPassword(passwordEncoder.encode(driverPassword));
        driverEntity.setRole(Role.DRIVER);
        driverEntity.setPrefecture(prefectureFound);

        UserEntity savedDriver = this.userRepository.save(driverEntity);

        driverCreatedEventSend.execute(new DriverCreatedEvent(
                savedDriver.getName(),
                savedDriver.getEmail(),
                driverPassword,
                prefectureFound.getName()
        ));
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "CREATE", "USER", savedDriver.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "cadastrou o motorista", savedDriver.getName(), savedDriver.getId()), java.util.Map.of(), AuditDetails.snapshot("name", savedDriver.getName(), "active", savedDriver.getActive()),
                java.util.List.of("name", "active")
        ));

        return this.userMapper.map(savedDriver);
    }
}
