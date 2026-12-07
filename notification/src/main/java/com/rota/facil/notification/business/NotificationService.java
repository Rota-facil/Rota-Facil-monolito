package com.rota.facil.notification.business;

import com.rota.facil.notification.domain.NotificationPriority;
import com.rota.facil.notification.domain.NotificationRecipientType;
import com.rota.facil.notification.domain.NotificationTargetType;
import com.rota.facil.notification.domain.NotificationType;
import com.rota.facil.notification.http.dto.response.NotificationResponse;
import com.rota.facil.notification.persistence.entities.NotificationEntity;
import com.rota.facil.notification.persistence.repositories.NotificationRepository;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository repository;

    @Transactional(readOnly = true)
    public Page<NotificationResponse> listMy(Pageable pageable, UserEntity user) {
        UUID recipientId = recipientId(user);
        if (recipientId == null) return Page.empty(pageable);
        return repository.findAllByRecipientIdOrderByCreatedAtDesc(recipientId, pageable).map(this::map);
    }

    @Transactional
    public void markAsRead(UUID notificationId, UserEntity user) {
        UUID recipientId = recipientId(user);
        if (recipientId != null) repository.markAsRead(notificationId, recipientId);
    }

    @Transactional
    public void registerTripStarted(com.rota.facil.messaging.events.internal.TripStartedNotificationEvent event) {
        saveTripLifecycle(event.tripId(), event.prefectureId(), event.tripName(), event.driver(), event.students(),
                NotificationType.TRIP_STARTED, NotificationPriority.MEDIUM,
                "Viagem iniciada", driverName(event.driver()) + " iniciou a viagem " + event.tripName() + ".");
    }

    @Transactional
    public void registerTripCancelled(com.rota.facil.messaging.events.internal.TripCancelledNotificationEvent event) {
        String reason = event.cancellationReason() == null || event.cancellationReason().isBlank()
                ? "Motivo não informado" : event.cancellationReason();
        saveTripLifecycle(event.tripId(), event.prefectureId(), event.tripName(), event.driver(), event.students(),
                NotificationType.TRIP_CANCELLED, NotificationPriority.HIGH,
                "Viagem cancelada", driverName(event.driver()) + " cancelou a viagem " + event.tripName()
                        + ". Motivo: " + reason + ".");
    }

    @Transactional
    public void registerTripFinished(com.rota.facil.messaging.events.internal.TripFinishedNotificationEvent event) {
        saveTripLifecycle(event.tripId(), event.prefectureId(), event.tripName(), event.driver(), event.students(),
                NotificationType.TRIP_FINISHED, NotificationPriority.MEDIUM,
                "Viagem finalizada", "A viagem " + event.tripName() + " foi finalizada.");
    }

    @Transactional
    public void registerStudentJoined(com.rota.facil.messaging.events.internal.StudentJoinedTripNotificationEvent event) {
        String message = event.student().name() + " entrou na viagem " + event.tripName() + ".";
        saveForDriverAndPrefecture(event.tripId(), event.prefectureId(), event.driver(),
                NotificationType.STUDENT_JOINED_TRIP, NotificationPriority.LOW, "Aluno entrou na viagem", message);
    }

    @Transactional
    public void registerStudentLeft(com.rota.facil.messaging.events.internal.StudentLeftTripNotificationEvent event) {
        String message = event.student().name() + " saiu da viagem " + event.tripName() + ".";
        saveForDriverAndPrefecture(event.tripId(), event.prefectureId(), event.driver(),
                NotificationType.STUDENT_LEFT_TRIP, NotificationPriority.MEDIUM, "Aluno saiu da viagem", message);
    }

    @Transactional
    public void registerBoardPointArrival(com.rota.facil.messaging.events.internal.BoardPointArrivalNotificationEvent event) {
        String message = driverName(event.driver()) + " chegou ao ponto " + event.boardPointName() + ".";
        saveArrival(event.tripId(), event.prefectureId(), event.boardPointId(), event.driver(), event.students(),
                NotificationType.BOARD_POINT_ARRIVAL, "Chegada ao ponto", message, NotificationTargetType.BOARD_POINT);
    }

    @Transactional
    public void registerInstitutionArrival(com.rota.facil.messaging.events.internal.InstitutionArrivalNotificationEvent event) {
        String message = driverName(event.driver()) + " chegou à instituição " + event.institutionName() + ".";
        saveArrival(event.tripId(), event.prefectureId(), event.institutionId(), event.driver(), event.students(),
                NotificationType.INSTITUTION_ARRIVAL, "Chegada à instituição", message, NotificationTargetType.INSTITUTION);
    }

    private void saveTripLifecycle(UUID tripId, UUID prefectureId, String tripName,
                                   com.rota.facil.messaging.events.internal.NotificationRecipient driver,
                                   List<com.rota.facil.messaging.events.internal.NotificationRecipient> students,
                                   NotificationType type, NotificationPriority priority,
                                   String title, String message) {
        List<NotificationEntity> notifications = students.stream()
                .map(student -> notification(student.id(), NotificationRecipientType.STUDENT, type, title,
                        message, NotificationTargetType.TRIP, tripId, priority))
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));
        addDriverAndPrefecture(notifications, tripId, prefectureId, driver, type, title, message, priority);
        repository.saveAll(notifications);
    }

    private void saveArrival(UUID tripId, UUID prefectureId, UUID targetId,
                             com.rota.facil.messaging.events.internal.NotificationRecipient driver,
                             List<com.rota.facil.messaging.events.internal.NotificationRecipient> students,
                             NotificationType type, String title, String message, NotificationTargetType targetType) {
        List<NotificationEntity> notifications = students.stream()
                .map(student -> notification(student.id(), NotificationRecipientType.STUDENT, type, title,
                        message, targetType, targetId, NotificationPriority.LOW))
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));
        addDriverAndPrefecture(notifications, tripId, prefectureId, driver, type, title, message, NotificationPriority.LOW);
        repository.saveAll(notifications);
    }

    private void saveForDriverAndPrefecture(UUID tripId, UUID prefectureId,
                                            com.rota.facil.messaging.events.internal.NotificationRecipient driver,
                                            NotificationType type, NotificationPriority priority,
                                            String title, String message) {
        List<NotificationEntity> notifications = new java.util.ArrayList<>();
        addDriverAndPrefecture(notifications, tripId, prefectureId, driver, type, title, message, priority);
        repository.saveAll(notifications);
    }

    private void addDriverAndPrefecture(List<NotificationEntity> notifications, UUID tripId, UUID prefectureId,
                                        com.rota.facil.messaging.events.internal.NotificationRecipient driver,
                                        NotificationType type, String title, String message, NotificationPriority priority) {
        if (driver != null) notifications.add(notification(driver.id(), NotificationRecipientType.DRIVER, type,
                title, message, NotificationTargetType.TRIP, tripId, priority));
        notifications.add(notification(prefectureId, NotificationRecipientType.PREFECTURE, type,
                title, message, NotificationTargetType.TRIP, tripId, priority));
    }

    private NotificationEntity notification(UUID recipientId, NotificationRecipientType recipientType,
                                            NotificationType type, String title, String message,
                                            NotificationTargetType targetType, UUID targetId,
                                            NotificationPriority priority) {
        return NotificationEntity.builder().recipientId(recipientId).recipientType(recipientType)
                .notificationType(type).title(title).message(message).targetType(targetType).targetId(targetId)
                .priority(priority).build();
    }

    private UUID recipientId(UserEntity user) {
        if (user == null || user.getRole() == Role.SUPERUSER) return null;
        return user.getRole() == Role.ADMIN && user.getPrefecture() != null
                ? user.getPrefecture().getId() : user.getId();
    }

    private String driverName(com.rota.facil.messaging.events.internal.NotificationRecipient driver) {
        return driver == null || driver.name() == null || driver.name().isBlank() ? "O motorista" : "O motorista " + driver.name();
    }

    private NotificationResponse map(NotificationEntity n) {
        return new NotificationResponse(n.getId(), n.getRecipientId(), n.getRecipientType(), n.getNotificationType(),
                n.getTitle(), n.getMessage(), n.getTargetType(), n.getTargetId(), n.getPriority(), n.isRead(), n.getCreatedAt());
    }
}
