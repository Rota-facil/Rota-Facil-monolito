package com.rota.facil.notification.http.dto.response;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.notification.domain.*;
import java.util.UUID;
import java.time.LocalDateTime;

class NotificationResponseTest {
    @Test void shouldPreserveResponseFields() {
        var id = UUID.randomUUID();
        var recipient = UUID.randomUUID();
        var target = UUID.randomUUID();
        var created = LocalDateTime.of(2026, 12, 7, 10, 0);
        var response = new NotificationResponse(id, recipient, NotificationRecipientType.STUDENT,
                NotificationType.TRIP_STARTED, "Viagem iniciada", "Mensagem", NotificationTargetType.TRIP,
                target, NotificationPriority.MEDIUM, true, created);
        assertEquals(id, response.id());
        assertEquals(recipient, response.recipientId());
        assertEquals(NotificationRecipientType.STUDENT, response.recipientType());
        assertEquals(NotificationType.TRIP_STARTED, response.notificationType());
        assertEquals("Viagem iniciada", response.title());
        assertEquals("Mensagem", response.message());
        assertEquals(NotificationTargetType.TRIP, response.targetType());
        assertEquals(target, response.targetId());
        assertEquals(NotificationPriority.MEDIUM, response.priority());
        assertTrue(response.read());
        assertEquals(created, response.createdAt());
    }
}
