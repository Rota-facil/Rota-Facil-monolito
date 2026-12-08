package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class DriverCreatedEventTest {
    @Test
    void shouldPreserveEventPayload() {
        String name = "name-example";
        String email = "email-example";
        String password = "password-example";
        String prefectureName = "prefectureName-example";
        var event = new DriverCreatedEvent(name, email, password, prefectureName);
        assertEquals(name, event.name());
        assertEquals(email, event.email());
        assertEquals(password, event.password());
        assertEquals(prefectureName, event.prefectureName());
    }

    @Test
    void shouldCompareEqualPayloads() {
        String name = "name-example";
        String email = "email-example";
        String password = "password-example";
        String prefectureName = "prefectureName-example";
        var first = new DriverCreatedEvent(name, email, password, prefectureName);
        var second = new DriverCreatedEvent(name, email, password, prefectureName);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
