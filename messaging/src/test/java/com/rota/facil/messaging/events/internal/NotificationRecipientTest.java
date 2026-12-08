package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class NotificationRecipientTest {
    @Test
    void shouldPreserveEventPayload() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
        String name = "name-example";
        var event = new NotificationRecipient(id, name);
        assertEquals(id, event.id());
        assertEquals(name, event.name());
    }

    @Test
    void shouldCompareEqualPayloads() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
        String name = "name-example";
        var first = new NotificationRecipient(id, name);
        var second = new NotificationRecipient(id, name);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
