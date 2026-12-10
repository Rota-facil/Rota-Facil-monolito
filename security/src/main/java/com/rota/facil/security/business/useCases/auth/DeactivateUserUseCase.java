package com.rota.facil.security.business.useCases.auth;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.audit.business.useCases.RecordAuditEventUseCase;
import com.rota.facil.audit.domain.AuditAction;
import com.rota.facil.audit.domain.AuditResourceType;
import com.rota.facil.audit.domain.RegisterAuditEventData;
import com.rota.facil.security.persistence.repositories.UserTokenRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@UseCase
@RequiredArgsConstructor
public class DeactivateUserUseCase {
    private final UserRepository userRepository;
    private final UserTokenRepository userTokenRepository;
    private final RecordAuditEventUseCase recordAuditEventUseCase;

    @Transactional
    public void execute(UserEntity currentUser) {
        var prefectureId = currentUser.getPrefecture() == null
                ? null
                : currentUser.getPrefecture().getId();
        boolean activeBefore = currentUser.getActive();

        currentUser.deactivate();

        this.userRepository.save(currentUser);
        this.userTokenRepository.deleteByUserId(currentUser.getId());

        this.recordAuditEventUseCase.execute(new RegisterAuditEventData(
                AuditAction.USER_ACCOUNT_STATUS_CHANGED,
                AuditResourceType.USER,
                currentUser.getId(),
                currentUser.getId(),
                currentUser.getName(),
                currentUser.getEmail(),
                currentUser.getRole().name(),
                prefectureId,
                true,
                AuditDetails.action(currentUser.getName(), "desativou a própria conta", currentUser.getName(), currentUser.getId()),
                java.util.Map.of("active", activeBefore),
                java.util.Map.of("active", false),
                java.util.List.of("active")
        ));
    }
}
