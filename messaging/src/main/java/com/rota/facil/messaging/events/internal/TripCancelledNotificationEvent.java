package com.rota.facil.messaging.events.internal;

import java.util.List;
import java.util.UUID;

public record TripCancelledNotificationEvent(
        UUID tripId,
        UUID prefectureId,
        String tripName,
        String cancellationReason,
        NotificationRecipient driver,
        List<NotificationRecipient> students
) {
}
