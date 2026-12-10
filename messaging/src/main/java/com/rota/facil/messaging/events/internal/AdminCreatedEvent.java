package com.rota.facil.messaging.events.internal;

import java.util.UUID;

public record AdminCreatedEvent(
        UUID prefectureId,
        String prefectureName,
        String name,
        String email,
        String password
) {
    @Override
    public String toString() {
        return "AdminCreatedEvent[credentials=REDACTED]";
    }
}
