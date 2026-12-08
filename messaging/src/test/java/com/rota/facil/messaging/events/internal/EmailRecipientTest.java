package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class EmailRecipientTest {
    @Test
    void shouldPreserveEventPayload() {
        String name = "name-example";
        String email = "email-example";
        var event = new EmailRecipient(name, email);
        assertEquals(name, event.name());
        assertEquals(email, event.email());
    }

    @Test
    void shouldCompareEqualPayloads() {
        String name = "name-example";
        String email = "email-example";
        var first = new EmailRecipient(name, email);
        var second = new EmailRecipient(name, email);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
