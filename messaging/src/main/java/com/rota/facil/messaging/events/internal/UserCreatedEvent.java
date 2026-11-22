package com.rota.facil.messaging.events.internal;

public record UserCreatedEvent(
        String name,
        String email,
        String prefectureName
) {
}
