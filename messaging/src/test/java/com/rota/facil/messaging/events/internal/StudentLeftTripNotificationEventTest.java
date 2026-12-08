package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class StudentLeftTripNotificationEventTest {
    @Test
    void shouldPreserveEventPayload() {
        UUID tripId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID prefectureId = UUID.fromString("00000000-0000-0000-0000-000000000002");
        String tripName = "tripName-example";
        NotificationRecipient driver = new NotificationRecipient(UUID.randomUUID(), "Motorista");
        NotificationRecipient student = new NotificationRecipient(UUID.randomUUID(), "Motorista");
        var event = new StudentLeftTripNotificationEvent(tripId, prefectureId, tripName, driver, student);
        assertEquals(tripId, event.tripId());
        assertEquals(prefectureId, event.prefectureId());
        assertEquals(tripName, event.tripName());
        assertEquals(driver, event.driver());
        assertEquals(student, event.student());
    }

    @Test
    void shouldCompareEqualPayloads() {
        UUID tripId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID prefectureId = UUID.fromString("00000000-0000-0000-0000-000000000002");
        String tripName = "tripName-example";
        NotificationRecipient driver = new NotificationRecipient(UUID.randomUUID(), "Motorista");
        NotificationRecipient student = new NotificationRecipient(UUID.randomUUID(), "Motorista");
        var first = new StudentLeftTripNotificationEvent(tripId, prefectureId, tripName, driver, student);
        var second = new StudentLeftTripNotificationEvent(tripId, prefectureId, tripName, driver, student);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
