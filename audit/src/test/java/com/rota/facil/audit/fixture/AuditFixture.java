package com.rota.facil.audit.fixture;

import com.rota.facil.audit.domain.*;
import com.rota.facil.audit.persistence.entities.AuditEventEntity;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import java.util.*;
import java.time.LocalDateTime;

public final class AuditFixture {
    private AuditFixture() {}
    public static RegisterAuditEventData data(boolean successful) {
        return new RegisterAuditEventData(AuditAction.UPDATE, AuditResourceType.USER,
                UUID.randomUUID(), UUID.randomUUID(), "Gestor", "gestor@example.com", "ADMIN",
                UUID.randomUUID(), successful, "Alteracao de cadastro",
                Map.of("active", false), Map.of("active", true), List.of("active"));
    }
    public static AuditEventEntity entity(RegisterAuditEventData data) {
        return AuditEventEntity.builder().id(UUID.randomUUID()).occurredAt(LocalDateTime.of(2026, 12, 1, 10, 0))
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
                .build();
    }
    public static UserEntity user(Role role, UUID prefectureId) {
        return UserEntity.builder().id(UUID.randomUUID()).role(role)
                .prefecture(prefectureId == null ? null : PrefectureEntity.builder().id(prefectureId).build()).build();
    }
}
