package com.rota.facil.messaging.events.internal;

import java.util.List;
import java.util.UUID;

public record TripCancelledEvent(
        UUID tripId,
        String tripName,
        String cancellationReason,
        List<EmailRecipient> students,
        EmailRecipient driver
) {
}
