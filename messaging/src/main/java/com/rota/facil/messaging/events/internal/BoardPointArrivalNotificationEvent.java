package com.rota.facil.messaging.events.internal;

import java.util.List;
import java.util.UUID;

public record BoardPointArrivalNotificationEvent(
        UUID tripId,
        UUID prefectureId,
        String tripName,
        UUID boardPointId,
        String boardPointName,
        boolean returnTrip,
        NotificationRecipient driver,
        List<NotificationRecipient> students
) {
}
