package com.rota.facil.places.business.useCases.institutions;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.places.business.helpers.institutions.FindInstitutionByIdHelper;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import com.rota.facil.places.persistence.repositories.InstitutionRepository;
import com.rota.facil.places.domain.intermodule.ports.journey.ValidateInstitutionDeactivationPort;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class DeleteInstitutionUseCase {
    private final FindInstitutionByIdHelper findInstitutionByIdHelper;
    private final InstitutionRepository institutionRepository;
    private final ValidateInstitutionDeactivationPort validateInstitutionDeactivationPort;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

    @Transactional
    public void execute(UUID institutionId, UserEntity currentUser) {
        InstitutionEntity institution = findInstitutionByIdHelper.execute(
                institutionId,
                currentUser.getPrefecture().getId()
        );

        validateInstitutionDeactivationPort.execute(institutionId);

        boolean activeBefore = institution.getActive();
        institution.deactivate();
        institutionRepository.save(institution);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "DELETE", "INSTITUTION", institution.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "desativou a instituição", institution.getName(), institution.getId()), java.util.Map.of("active", activeBefore),
                java.util.Map.of("active", false), java.util.List.of("active")
        ));
    }
}
