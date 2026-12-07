package com.rota.facil.notification.http.dto.response;

import com.rota.facil.notification.domain.NotificationPriority;
import com.rota.facil.notification.domain.NotificationRecipientType;
import com.rota.facil.notification.domain.NotificationTargetType;
import com.rota.facil.notification.domain.NotificationType;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        UUID recipientId,
        NotificationRecipientType recipientType,
        NotificationType notificationType,
        String title,
        String message,
        NotificationTargetType targetType,
        UUID targetId,
        NotificationPriority priority,
        boolean read,
        LocalDateTime createdAt
) {
}
