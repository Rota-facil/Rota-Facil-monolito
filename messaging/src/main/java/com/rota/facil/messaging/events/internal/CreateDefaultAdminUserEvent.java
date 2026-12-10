package com.rota.facil.messaging.events.internal;

import java.util.UUID;

public record CreateDefaultAdminUserEvent(
        UUID prefectureId,
        String prefectureName,
        String name,
        String email,
        String cpf,
        String password
) {
    @Override
    public String toString() {
        return "CreateDefaultAdminUserEvent[credentials=REDACTED]";
    }
}
