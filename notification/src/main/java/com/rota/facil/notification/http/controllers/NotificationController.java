package com.rota.facil.notification.http.controllers;

import com.rota.facil.notification.business.NotificationService;
import com.rota.facil.notification.http.dto.response.NotificationResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping("/my")
    public ResponseEntity<Page<NotificationResponse>> listMyNotifications(
            @PageableDefault Pageable pageable,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        return ResponseEntity.ok(notificationService.listMy(pageable, currentUser));
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(
            @PathVariable UUID notificationId,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        notificationService.markAsRead(notificationId, currentUser);
        return ResponseEntity.noContent().build();
    }
}
