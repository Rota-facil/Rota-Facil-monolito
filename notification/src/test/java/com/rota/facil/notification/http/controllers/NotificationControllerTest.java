package com.rota.facil.notification.http.controllers;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.notification.domain.*;
import java.util.UUID;
import java.time.LocalDateTime;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import com.rota.facil.notification.business.NotificationService;
import com.rota.facil.notification.http.dto.response.NotificationResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class NotificationControllerTest {
    @Mock NotificationService service;
    @InjectMocks NotificationController controller;

    @Test void shouldListNotifications() {
        var user = UserEntity.builder().id(UUID.randomUUID()).build();
        var pageable = PageRequest.of(0, 10);
        var notification = new NotificationResponse(UUID.randomUUID(), user.getId(), NotificationRecipientType.STUDENT,
                NotificationType.TRIP_STARTED, "Viagem iniciada", "Mensagem", NotificationTargetType.TRIP,
                UUID.randomUUID(), NotificationPriority.MEDIUM, false, LocalDateTime.now());
        when(service.listMy(pageable, user)).thenReturn(new PageImpl<>(List.of(notification), pageable, 1));
        var response = controller.listMyNotifications(pageable, user);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of(notification), response.getBody().getContent());
        assertEquals(1, response.getBody().getTotalElements());
        verify(service).listMy(pageable, user);
    }

    @Test void shouldReturnEmptyPage() {
        var user = UserEntity.builder().id(UUID.randomUUID()).build();
        var pageable = PageRequest.of(0, 10);
        when(service.listMy(pageable, user)).thenReturn(Page.empty(pageable));
        var response = controller.listMyNotifications(pageable, user);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
        verify(service).listMy(pageable, user);
    }

    @Test void shouldMarkNotificationAsRead() {
        var user = UserEntity.builder().id(UUID.randomUUID()).build();
        var id = UUID.randomUUID();
        var response = controller.markAsRead(id, user);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(service).markAsRead(id, user);
    }
}
