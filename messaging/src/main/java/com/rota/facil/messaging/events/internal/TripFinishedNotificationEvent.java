package com.rota.facil.messaging.events.internal;

import java.util.List;
import java.util.UUID;

public record TripFinishedNotificationEvent(
        UUID tripId,
        UUID prefectureId,
        String tripName,
        NotificationRecipient driver,
        List<NotificationRecipient> students
) {
}
