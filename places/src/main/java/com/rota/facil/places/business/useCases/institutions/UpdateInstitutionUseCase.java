package com.rota.facil.places.business.useCases.institutions;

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

        institution.update(updateData);

        InstitutionEntity saved = institutionRepository.save(institution);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "UPDATE", "INSTITUTION", saved.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                "Instituição atualizada", java.util.Map.of(), java.util.Map.of(), java.util.List.of()
        ));
        return institutionMapper.mapToResponse(saved);
    }
}
