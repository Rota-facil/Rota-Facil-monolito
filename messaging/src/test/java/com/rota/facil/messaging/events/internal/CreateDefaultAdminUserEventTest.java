package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class CreateDefaultAdminUserEventTest {
    @Test
    void shouldPreserveEventPayload() {
        UUID prefectureId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        String prefectureName = "prefectureName-example";
        String name = "name-example";
        String email = "email-example";
        String cpf = "cpf-example";
        String password = "password-example";
        var event = new CreateDefaultAdminUserEvent(prefectureId, prefectureName, name, email, cpf, password);
        assertEquals(prefectureId, event.prefectureId());
        assertEquals(prefectureName, event.prefectureName());
        assertEquals(name, event.name());
        assertEquals(email, event.email());
        assertEquals(cpf, event.cpf());
        assertEquals(password, event.password());
    }

    @Test
    void shouldCompareEqualPayloads() {
        UUID prefectureId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        String prefectureName = "prefectureName-example";
        String name = "name-example";
        String email = "email-example";
        String cpf = "cpf-example";
        String password = "password-example";
        var first = new CreateDefaultAdminUserEvent(prefectureId, prefectureName, name, email, cpf, password);
        var second = new CreateDefaultAdminUserEvent(prefectureId, prefectureName, name, email, cpf, password);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
