package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class UserCreatedEventTest {
    @Test
    void shouldPreserveEventPayload() {
        String name = "name-example";
        String email = "email-example";
        String prefectureName = "prefectureName-example";
        var event = new UserCreatedEvent(name, email, prefectureName);
        assertEquals(name, event.name());
        assertEquals(email, event.email());
        assertEquals(prefectureName, event.prefectureName());
    }

    @Test
    void shouldCompareEqualPayloads() {
        String name = "name-example";
        String email = "email-example";
        String prefectureName = "prefectureName-example";
        var first = new UserCreatedEvent(name, email, prefectureName);
        var second = new UserCreatedEvent(name, email, prefectureName);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
