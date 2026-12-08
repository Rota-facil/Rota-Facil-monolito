package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class PrefectureApplicationEvaluatedEventTest {
    @Test
    void shouldPreserveEventPayload() {
        String prefectureName = "prefectureName-example";
        String responsibleName = "responsibleName-example";
        String responsibleEmail = "responsibleEmail-example";
        String status = "status-example";
        String rejectionReason = "rejectionReason-example";
        String trackingUrl = "trackingUrl-example";
        var event = new PrefectureApplicationEvaluatedEvent(prefectureName, responsibleName, responsibleEmail, status, rejectionReason, trackingUrl);
        assertEquals(prefectureName, event.prefectureName());
        assertEquals(responsibleName, event.responsibleName());
        assertEquals(responsibleEmail, event.responsibleEmail());
        assertEquals(status, event.status());
        assertEquals(rejectionReason, event.rejectionReason());
        assertEquals(trackingUrl, event.trackingUrl());
    }

    @Test
    void shouldCompareEqualPayloads() {
        String prefectureName = "prefectureName-example";
        String responsibleName = "responsibleName-example";
        String responsibleEmail = "responsibleEmail-example";
        String status = "status-example";
        String rejectionReason = "rejectionReason-example";
        String trackingUrl = "trackingUrl-example";
        var first = new PrefectureApplicationEvaluatedEvent(prefectureName, responsibleName, responsibleEmail, status, rejectionReason, trackingUrl);
        var second = new PrefectureApplicationEvaluatedEvent(prefectureName, responsibleName, responsibleEmail, status, rejectionReason, trackingUrl);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
