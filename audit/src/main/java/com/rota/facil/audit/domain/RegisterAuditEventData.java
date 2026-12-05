package com.rota.facil.audit.domain;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record RegisterAuditEventData(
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
}
