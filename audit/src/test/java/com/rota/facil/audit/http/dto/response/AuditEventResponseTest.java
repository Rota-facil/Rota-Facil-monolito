package com.rota.facil.audit.http.dto.response;

import com.rota.facil.audit.domain.*;
import com.rota.facil.audit.persistence.entities.AuditEventEntity;
import com.rota.facil.audit.http.dto.response.AuditEventResponse;
import com.rota.facil.audit.fixture.AuditFixture;
import java.util.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AuditEventResponseTest {
    @Test void shouldMapAllFields() {
        var entity = AuditFixture.entity(AuditFixture.data(false));
        var response = AuditEventResponse.from(entity);
        assertEquals(entity.getId(), response.id());
        assertEquals(entity.getOccurredAt(), response.occurredAt());
        assertEquals(entity.getAction(), response.action());
        assertEquals(entity.getResourceType(), response.resourceType());
        assertEquals(entity.getResourceId(), response.resourceId());
        assertEquals(entity.getActorId(), response.actorId());
        assertEquals(entity.getActorName(), response.actorName());
        assertEquals(entity.getActorEmail(), response.actorEmail());
        assertEquals(entity.getActorRole(), response.actorRole());
        assertEquals(entity.getPrefectureId(), response.prefectureId());
        assertEquals(entity.isSuccessful(), response.successful());
        assertEquals(entity.getDescription(), response.description());
        assertEquals(entity.getBeforeData(), response.beforeData());
        assertEquals(entity.getAfterData(), response.afterData());
        assertEquals(entity.getChangedFields(), response.changedFields());
    }
    @Test void shouldPreserveOptionalNullFields() {
        var entity = AuditEventEntity.builder().action(AuditAction.CREATE).resourceType(AuditResourceType.USER).successful(true).build();
        var response = AuditEventResponse.from(entity);
        assertEquals(AuditAction.CREATE, response.action());
        assertTrue(response.successful());
        assertNull(response.actorId());
        assertNull(response.beforeData());
        assertNull(response.afterData());
        assertNull(response.changedFields());
    }
}
