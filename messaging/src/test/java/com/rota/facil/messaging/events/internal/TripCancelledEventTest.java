package com.rota.facil.messaging.events.internal;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class TripCancelledEventTest {
    @Test
    void shouldPreserveEventPayload() {
        UUID tripId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        String tripName = "tripName-example";
        String cancellationReason = "cancellationReason-example";
        List<EmailRecipient> students = List.of(new EmailRecipient("Aluno", "student@example.com"));
        EmailRecipient driver = new EmailRecipient("Motorista", "driver@example.com");
        var event = new TripCancelledEvent(tripId, tripName, cancellationReason, students, driver);
        assertEquals(tripId, event.tripId());
        assertEquals(tripName, event.tripName());
        assertEquals(cancellationReason, event.cancellationReason());
        assertEquals(students, event.students());
        assertEquals(driver, event.driver());
    }

    @Test
    void shouldCompareEqualPayloads() {
        UUID tripId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        String tripName = "tripName-example";
        String cancellationReason = "cancellationReason-example";
        List<EmailRecipient> students = List.of(new EmailRecipient("Aluno", "student@example.com"));
        EmailRecipient driver = new EmailRecipient("Motorista", "driver@example.com");
        var first = new TripCancelledEvent(tripId, tripName, cancellationReason, students, driver);
        var second = new TripCancelledEvent(tripId, tripName, cancellationReason, students, driver);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
