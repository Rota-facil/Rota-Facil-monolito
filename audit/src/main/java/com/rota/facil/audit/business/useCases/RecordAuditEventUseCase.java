package com.rota.facil.audit.business.useCases;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.audit.domain.RegisterAuditEventData;
import com.rota.facil.audit.persistence.entities.AuditEventEntity;
import com.rota.facil.audit.persistence.repositories.AuditEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@UseCase
@RequiredArgsConstructor
public class RecordAuditEventUseCase {
    private final AuditEventRepository auditEventRepository;

    @Transactional
    public void execute(RegisterAuditEventData data) {
        auditEventRepository.save(AuditEventEntity.builder()
                .occurredAt(LocalDateTime.now())
                .action(data.action())
                .resourceType(data.resourceType())
                .resourceId(data.resourceId())
                .actorId(data.actorId())
                .actorName(data.actorName())
                .actorEmail(data.actorEmail())
                .actorRole(data.actorRole())
                .prefectureId(data.prefectureId())
                .successful(data.successful())
                .description(data.description())
                .beforeData(data.beforeData())
                .afterData(data.afterData())
                .changedFields(data.changedFields())
                .build());
    }
}
