package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class InstitutionArrivalNotificationEventTest {
    @Test
    void shouldPreserveEventPayload() {
        UUID tripId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID prefectureId = UUID.fromString("00000000-0000-0000-0000-000000000002");
        String tripName = "tripName-example";
        UUID institutionId = UUID.fromString("00000000-0000-0000-0000-000000000004");
        String institutionName = "institutionName-example";
        boolean returnTrip = true;
        NotificationRecipient driver = new NotificationRecipient(UUID.randomUUID(), "Motorista");
        List<NotificationRecipient> students = List.of(new NotificationRecipient(UUID.randomUUID(), "Aluno"));
        var event = new InstitutionArrivalNotificationEvent(tripId, prefectureId, tripName, institutionId, institutionName, returnTrip, driver, students);
        assertEquals(tripId, event.tripId());
        assertEquals(prefectureId, event.prefectureId());
        assertEquals(tripName, event.tripName());
        assertEquals(institutionId, event.institutionId());
        assertEquals(institutionName, event.institutionName());
        assertEquals(returnTrip, event.returnTrip());
        assertEquals(driver, event.driver());
        assertEquals(students, event.students());
    }

    @Test
    void shouldCompareEqualPayloads() {
        UUID tripId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID prefectureId = UUID.fromString("00000000-0000-0000-0000-000000000002");
        String tripName = "tripName-example";
        UUID institutionId = UUID.fromString("00000000-0000-0000-0000-000000000004");
        String institutionName = "institutionName-example";
        boolean returnTrip = true;
        NotificationRecipient driver = new NotificationRecipient(UUID.randomUUID(), "Motorista");
        List<NotificationRecipient> students = List.of(new NotificationRecipient(UUID.randomUUID(), "Aluno"));
        var first = new InstitutionArrivalNotificationEvent(tripId, prefectureId, tripName, institutionId, institutionName, returnTrip, driver, students);
        var second = new InstitutionArrivalNotificationEvent(tripId, prefectureId, tripName, institutionId, institutionName, returnTrip, driver, students);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
