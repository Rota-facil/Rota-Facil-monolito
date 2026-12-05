package com.rota.facil.audit.business.useCases;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.audit.http.dto.response.AuditEventResponse;
import com.rota.facil.audit.persistence.entities.AuditEventEntity;
import com.rota.facil.audit.persistence.repositories.AuditEventRepository;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@UseCase
@RequiredArgsConstructor
public class ListAuditEventsUseCase {
    private final AuditEventRepository auditEventRepository;

    public Page<AuditEventResponse> execute(UserEntity currentUser, Pageable pageable) {
        Page<AuditEventEntity> events = currentUser.getRole() == Role.SUPERUSER
                ? auditEventRepository.findAllByOrderByOccurredAtDesc(pageable)
                : auditEventRepository.findAllByPrefectureIdOrderByOccurredAtDesc(
                        currentUser.getPrefecture().getId(), pageable);

        return events.map(AuditEventResponse::from);
    }
}
