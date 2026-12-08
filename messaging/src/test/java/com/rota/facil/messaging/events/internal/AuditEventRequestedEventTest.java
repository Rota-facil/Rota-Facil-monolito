package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class AuditEventRequestedEventTest {
    @Test
    void shouldPreserveEventPayload() {
        String action = "action-example";
        String resourceType = "resourceType-example";
        UUID resourceId = UUID.fromString("00000000-0000-0000-0000-000000000003");
        UUID actorId = UUID.fromString("00000000-0000-0000-0000-000000000004");
        String actorName = "actorName-example";
        String actorEmail = "actorEmail-example";
        String actorRole = "actorRole-example";
        UUID prefectureId = UUID.fromString("00000000-0000-0000-0000-000000000008");
        boolean successful = true;
        String description = "description-example";
        Map<String, Object> beforeData = Map.of("status", "beforeData");
        Map<String, Object> afterData = Map.of("status", "afterData");
        List<String> changedFields = List.of("status");
        var event = new AuditEventRequestedEvent(action, resourceType, resourceId, actorId, actorName, actorEmail, actorRole, prefectureId, successful, description, beforeData, afterData, changedFields);
        assertEquals(action, event.action());
        assertEquals(resourceType, event.resourceType());
        assertEquals(resourceId, event.resourceId());
        assertEquals(actorId, event.actorId());
        assertEquals(actorName, event.actorName());
        assertEquals(actorEmail, event.actorEmail());
        assertEquals(actorRole, event.actorRole());
        assertEquals(prefectureId, event.prefectureId());
        assertEquals(successful, event.successful());
        assertEquals(description, event.description());
        assertEquals(beforeData, event.beforeData());
        assertEquals(afterData, event.afterData());
        assertEquals(changedFields, event.changedFields());
    }

    @Test
    void shouldCompareEqualPayloads() {
        String action = "action-example";
        String resourceType = "resourceType-example";
        UUID resourceId = UUID.fromString("00000000-0000-0000-0000-000000000003");
        UUID actorId = UUID.fromString("00000000-0000-0000-0000-000000000004");
        String actorName = "actorName-example";
        String actorEmail = "actorEmail-example";
        String actorRole = "actorRole-example";
        UUID prefectureId = UUID.fromString("00000000-0000-0000-0000-000000000008");
        boolean successful = true;
        String description = "description-example";
        Map<String, Object> beforeData = Map.of("status", "beforeData");
        Map<String, Object> afterData = Map.of("status", "afterData");
        List<String> changedFields = List.of("status");
        var first = new AuditEventRequestedEvent(action, resourceType, resourceId, actorId, actorName, actorEmail, actorRole, prefectureId, successful, description, beforeData, afterData, changedFields);
        var second = new AuditEventRequestedEvent(action, resourceType, resourceId, actorId, actorName, actorEmail, actorRole, prefectureId, successful, description, beforeData, afterData, changedFields);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
