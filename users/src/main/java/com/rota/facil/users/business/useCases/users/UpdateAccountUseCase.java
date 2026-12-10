package com.rota.facil.users.business.useCases.users;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.annotations.UseCase;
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

@UseCase
@RequiredArgsConstructor
public class UpdateAccountUseCase {
    private final ValidateEmailHelper validateEmailHelper;
    private final ValidateCpfHelper validateCpfHelper;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

    public UserResponse execute(UserEntity currentUser, UpdateAccountRequest request) {
        UpdateUserData updateUserData = this.userMapper.map(request);

        if (updateUserData.email() != null && !java.util.Objects.equals(currentUser.getEmail(), updateUserData.email())) this.validateEmailHelper.execute(updateUserData.email());
        if (updateUserData.cpf() != null && !java.util.Objects.equals(currentUser.getCpf(), updateUserData.cpf())) this.validateCpfHelper.execute(updateUserData.cpf());

        var before = auditData(currentUser);
        String actorName = currentUser.getName();
        String actorEmail = currentUser.getEmail();

        currentUser.update(updateUserData);

        UserEntity saved = this.userRepository.save(currentUser);
        var after = auditData(saved);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "UPDATE", "USER", saved.getId(), saved.getId(), actorName, actorEmail,
                saved.getRole().name(), saved.getPrefecture() == null ? null : saved.getPrefecture().getId(), true,
                AuditDetails.updated(actorName, "a própria conta", (String) before.get("name"), saved.getId(), before, after),
                before, after, AuditDetails.changedFields(before, after)
        ));
        return this.userMapper.map(saved);
    }

    private static java.util.Map<String, Object> auditData(UserEntity entity) {
        return AuditDetails.snapshot("name", entity.getName(),
                "email", entity.getEmail(),
                "cpf", entity.getCpf());
    }
}
