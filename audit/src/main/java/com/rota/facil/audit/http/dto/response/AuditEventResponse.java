package com.rota.facil.audit.http.dto.response;

import com.rota.facil.audit.domain.AuditAction;
import com.rota.facil.audit.domain.AuditResourceType;
import com.rota.facil.audit.persistence.entities.AuditEventEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record AuditEventResponse(
        UUID id,
        LocalDateTime occurredAt,
        AuditAction action,
        AuditResourceType resourceType,
        UUID resourceId,
        UUID actorId,
        String actorName,
        String actorEmail,
        String actorRole,
        UUID prefectureId,
        boolean successful,
        String description,
        Map<String, Object> beforeData,
        Map<String, Object> afterData,
        List<String> changedFields
) {
    public static AuditEventResponse from(AuditEventEntity entity) {
        return new AuditEventResponse(
                entity.getId(), entity.getOccurredAt(), entity.getAction(), entity.getResourceType(),
                entity.getResourceId(), entity.getActorId(), entity.getActorName(), entity.getActorEmail(),
                entity.getActorRole(), entity.getPrefectureId(), entity.isSuccessful(), entity.getDescription(),
                entity.getBeforeData(), entity.getAfterData(), entity.getChangedFields()
        );
    }
}
