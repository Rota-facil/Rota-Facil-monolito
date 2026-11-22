package com.rota.facil.messaging.events.internal;

public record DocumentEvaluatedEvent(
        String name,
        String email,
        String documentType,
        String status
) {
}
