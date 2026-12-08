package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class TripCancelledNotificationEventTest {
    @Test
    void shouldPreserveEventPayload() {
        UUID tripId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID prefectureId = UUID.fromString("00000000-0000-0000-0000-000000000002");
        String tripName = "tripName-example";
        String cancellationReason = "cancellationReason-example";
        NotificationRecipient driver = new NotificationRecipient(UUID.randomUUID(), "Motorista");
        List<NotificationRecipient> students = List.of(new NotificationRecipient(UUID.randomUUID(), "Aluno"));
        var event = new TripCancelledNotificationEvent(tripId, prefectureId, tripName, cancellationReason, driver, students);
        assertEquals(tripId, event.tripId());
        assertEquals(prefectureId, event.prefectureId());
        assertEquals(tripName, event.tripName());
        assertEquals(cancellationReason, event.cancellationReason());
        assertEquals(driver, event.driver());
        assertEquals(students, event.students());
    }

    @Test
    void shouldCompareEqualPayloads() {
        UUID tripId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID prefectureId = UUID.fromString("00000000-0000-0000-0000-000000000002");
        String tripName = "tripName-example";
        String cancellationReason = "cancellationReason-example";
        NotificationRecipient driver = new NotificationRecipient(UUID.randomUUID(), "Motorista");
        List<NotificationRecipient> students = List.of(new NotificationRecipient(UUID.randomUUID(), "Aluno"));
        var first = new TripCancelledNotificationEvent(tripId, prefectureId, tripName, cancellationReason, driver, students);
        var second = new TripCancelledNotificationEvent(tripId, prefectureId, tripName, cancellationReason, driver, students);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
