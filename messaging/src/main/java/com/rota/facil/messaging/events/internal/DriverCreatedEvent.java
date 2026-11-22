package com.rota.facil.messaging.events.internal;

public record DriverCreatedEvent(
        String name,
        String email,
        String password,
        String prefectureName
) {
}
