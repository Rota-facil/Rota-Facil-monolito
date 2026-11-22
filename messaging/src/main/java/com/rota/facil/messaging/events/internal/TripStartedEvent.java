package com.rota.facil.messaging.events.internal;

import java.util.List;
import java.util.UUID;

public record TripStartedEvent(
        UUID tripId,
        String tripName,
        List<EmailRecipient> students,
        EmailRecipient driver
) {
}
