package com.rota.facil.places.business.useCases.institutions;

import com.rota.facil.places.business.helpers.institutions.FindInstitutionByIdHelper;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import com.rota.facil.places.persistence.repositories.InstitutionRepository;
import com.rota.facil.messaging.events.internal.ValidateInstitutionDeactivationEvent;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class DeleteInstitutionUseCase {
    private final FindInstitutionByIdHelper findInstitutionByIdHelper;
    private final InstitutionRepository institutionRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void execute(UUID institutionId, UserEntity currentUser) {
        InstitutionEntity institution = findInstitutionByIdHelper.execute(
                institutionId,
                currentUser.getPrefecture().getId()
        );

        eventPublisher.publishEvent(new ValidateInstitutionDeactivationEvent(institutionId));

        institution.deactivate();
        institutionRepository.save(institution);
        eventPublisher.publishEvent(new AuditEventRequestedEvent(
                "DELETE", "INSTITUTION", institution.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                "Instituição desativada", java.util.Map.of("active", true),
                java.util.Map.of("active", false), java.util.List.of("active")
        ));
    }
}
