package com.rota.facil.notification.persistence.entities;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.notification.domain.*;
import java.util.UUID;
import java.time.LocalDateTime;

class NotificationEntityTest {
    @Test void shouldBuildUnreadNotification() {
        var recipient = UUID.randomUUID();
        var target = UUID.randomUUID();
        var entity = NotificationEntity.builder().recipientId(recipient).recipientType(NotificationRecipientType.STUDENT)
                .notificationType(NotificationType.TRIP_STARTED).title("Viagem iniciada").message("Mensagem")
                .targetType(NotificationTargetType.TRIP).targetId(target).priority(NotificationPriority.MEDIUM).build();
        assertEquals(recipient, entity.getRecipientId());
        assertEquals(NotificationRecipientType.STUDENT, entity.getRecipientType());
        assertEquals(NotificationType.TRIP_STARTED, entity.getNotificationType());
        assertEquals("Viagem iniciada", entity.getTitle());
        assertEquals("Mensagem", entity.getMessage());
        assertEquals(NotificationTargetType.TRIP, entity.getTargetType());
        assertEquals(target, entity.getTargetId());
        assertEquals(NotificationPriority.MEDIUM, entity.getPriority());
        assertFalse(entity.isRead());
    }
    @Test void shouldChangeReadState() {
        var entity = NotificationEntity.builder().read(false).build();
        entity.setRead(true);
        assertTrue(entity.isRead());
    }
}
