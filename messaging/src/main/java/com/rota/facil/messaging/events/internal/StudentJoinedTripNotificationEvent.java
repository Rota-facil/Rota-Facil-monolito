package com.rota.facil.messaging.events.internal;

import java.util.UUID;

public record StudentJoinedTripNotificationEvent(
        UUID tripId,
        UUID prefectureId,
        String tripName,
        NotificationRecipient driver,
        NotificationRecipient student
) {
}
