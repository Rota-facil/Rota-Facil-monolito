package com.rota.facil.messaging.events.internal;

import java.util.UUID;

public record StudentLeftTripNotificationEvent(
        UUID tripId,
        UUID prefectureId,
        String tripName,
        NotificationRecipient driver,
        NotificationRecipient student
) {
}
