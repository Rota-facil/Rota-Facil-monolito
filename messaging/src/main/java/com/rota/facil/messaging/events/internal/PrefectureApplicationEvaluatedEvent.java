package com.rota.facil.messaging.events.internal;

public record PrefectureApplicationEvaluatedEvent(
        String prefectureName,
        String responsibleName,
        String responsibleEmail,
        String status,
        String rejectionReason,
        String trackingUrl
) {
}
