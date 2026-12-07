package com.rota.facil.messaging.events.internal;

import java.util.List;
import java.util.UUID;

public record InstitutionArrivalNotificationEvent(
        UUID tripId,
        UUID prefectureId,
        String tripName,
        UUID institutionId,
        String institutionName,
        boolean returnTrip,
        NotificationRecipient driver,
        List<NotificationRecipient> students
) {
}
