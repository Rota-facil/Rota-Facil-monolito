package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class DocumentEvaluatedEventTest {
    @Test
    void shouldPreserveEventPayload() {
        String name = "name-example";
        String email = "email-example";
        String documentType = "documentType-example";
        String status = "status-example";
        var event = new DocumentEvaluatedEvent(name, email, documentType, status);
        assertEquals(name, event.name());
        assertEquals(email, event.email());
        assertEquals(documentType, event.documentType());
        assertEquals(status, event.status());
    }

    @Test
    void shouldCompareEqualPayloads() {
        String name = "name-example";
        String email = "email-example";
        String documentType = "documentType-example";
        String status = "status-example";
        var first = new DocumentEvaluatedEvent(name, email, documentType, status);
        var second = new DocumentEvaluatedEvent(name, email, documentType, status);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
