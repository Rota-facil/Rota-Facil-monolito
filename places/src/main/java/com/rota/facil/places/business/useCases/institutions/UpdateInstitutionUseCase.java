package com.rota.facil.places.business.useCases.institutions;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.places.business.helpers.institutions.FindInstitutionByIdHelper;
import com.rota.facil.places.domain.UpdateInstitutionData;
import com.rota.facil.places.http.dto.request.institutions.UpdateInstitutionRequest;
import com.rota.facil.places.http.dto.response.institutions.InstitutionResponse;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import com.rota.facil.places.persistence.mappers.InstitutionMapper;
import com.rota.facil.places.persistence.repositories.InstitutionRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class UpdateInstitutionUseCase {
    private final FindInstitutionByIdHelper findInstitutionByIdHelper;
    private final InstitutionRepository institutionRepository;
    private final InstitutionMapper institutionMapper;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

    @Transactional
    public InstitutionResponse execute(UUID institutionId, UpdateInstitutionRequest request, UserEntity currentUser) {
        InstitutionEntity institution = findInstitutionByIdHelper.execute(
                institutionId,
                currentUser.getPrefecture().getId()
        );
        UpdateInstitutionData updateData = institutionMapper.map(request);

        var before = auditData(institution);
        String actorName = currentUser.getName();

        institution.update(updateData);

        InstitutionEntity saved = institutionRepository.save(institution);
        var after = auditData(saved);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "UPDATE", "INSTITUTION", saved.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.updated(actorName, "a instituição", (String) before.get("name"), saved.getId(), before, after),
                before, after, AuditDetails.changedFields(before, after)
        ));
        return institutionMapper.mapToResponse(saved);
    }

    private static java.util.Map<String, Object> auditData(InstitutionEntity entity) {
        return AuditDetails.snapshot("name", entity.getName(),
                "latitude", entity.getLatitude(),
                "longitude", entity.getLongitude());
    }
}
