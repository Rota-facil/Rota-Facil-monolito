package com.rota.facil.notification.business;

import com.rota.facil.notification.domain.*;
import com.rota.facil.notification.persistence.entities.NotificationEntity;
import com.rota.facil.notification.persistence.repositories.NotificationRepository;
import com.rota.facil.messaging.events.internal.*;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import java.util.*;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {
    @Mock NotificationRepository repository;
    @InjectMocks NotificationService service;
    @Captor ArgumentCaptor<List<NotificationEntity>> notifications;
    private final UUID trip = UUID.randomUUID(), prefecture = UUID.randomUUID(), target = UUID.randomUUID();
    private final NotificationRecipient driver = new NotificationRecipient(UUID.randomUUID(), "Carlos");
    private final NotificationRecipient student = new NotificationRecipient(UUID.randomUUID(), "Ana");
    private final Pageable pageable = PageRequest.of(0, 10);

    private UserEntity user(Role role) {
        return UserEntity.builder().id(student.id()).role(role)
            .prefecture(PrefectureEntity.builder().id(prefecture).build()).build();
    }

    @Test void listsStudentNotificationsWithMappedFields() {
        var entity = NotificationEntity.builder().id(UUID.randomUUID()).recipientId(student.id())
            .recipientType(NotificationRecipientType.STUDENT).notificationType(NotificationType.TRIP_STARTED)
            .title("Viagem iniciada").message("Mensagem").targetType(NotificationTargetType.TRIP)
            .targetId(trip).priority(NotificationPriority.MEDIUM).read(true).createdAt(LocalDateTime.now()).build();
        when(repository.findAllByRecipientIdOrderByCreatedAtDesc(student.id(), pageable))
            .thenReturn(new PageImpl<>(List.of(entity), pageable, 1));
        var result = service.listMy(pageable, user(Role.STUDENT));
        assertEquals(1, result.getTotalElements());
        var response = result.getContent().getFirst();
        assertEquals(entity.getId(), response.id());
        assertEquals(entity.getRecipientId(), response.recipientId());
        assertEquals(entity.getRecipientType(), response.recipientType());
        assertEquals(entity.getNotificationType(), response.notificationType());
        assertEquals(entity.getTitle(), response.title());
        assertEquals(entity.getMessage(), response.message());
        assertEquals(entity.getTargetType(), response.targetType());
        assertEquals(entity.getTargetId(), response.targetId());
        assertEquals(entity.getPriority(), response.priority());
        assertEquals(entity.isRead(), response.read());
        assertEquals(entity.getCreatedAt(), response.createdAt());
        verify(repository).findAllByRecipientIdOrderByCreatedAtDesc(student.id(), pageable);
    }
    @Test void listsAdminNotificationsByPrefecture() {
        when(repository.findAllByRecipientIdOrderByCreatedAtDesc(prefecture, pageable)).thenReturn(Page.empty(pageable));
        assertTrue(service.listMy(pageable, user(Role.ADMIN)).isEmpty());
        verify(repository).findAllByRecipientIdOrderByCreatedAtDesc(prefecture, pageable);
    }
    @Test void returnsEmptyForSuperuser() {
        assertTrue(service.listMy(pageable, user(Role.SUPERUSER)).isEmpty());
        verifyNoInteractions(repository);
    }
    @Test void returnsEmptyForNullUser() {
        assertTrue(service.listMy(pageable, null).isEmpty());
        verifyNoInteractions(repository);
    }
    @Test void marksStudentNotificationAsRead() {
        service.markAsRead(target, user(Role.STUDENT));
        verify(repository).markAsRead(target, student.id());
    }
    @Test void marksAdminNotificationByPrefecture() {
        service.markAsRead(target, user(Role.ADMIN));
        verify(repository).markAsRead(target, prefecture);
    }
    @Test void doesNotMarkForSuperuser() {
        service.markAsRead(target, user(Role.SUPERUSER));
        verifyNoInteractions(repository);
    }
    @Test void doesNotMarkForNullUser() {
        service.markAsRead(target, null);
        verifyNoInteractions(repository);
    }
    private void check(NotificationType type, NotificationPriority priority, String title, String message,
                       NotificationTargetType studentTarget, UUID studentTargetId, boolean includeStudent, boolean includeDriver) {
        verify(repository).saveAll(notifications.capture());
        var saved = notifications.getValue();
        assertEquals(1 + (includeStudent ? 1 : 0) + (includeDriver ? 1 : 0), saved.size());
        for (var n : saved) {
            assertEquals(type, n.getNotificationType());
            assertEquals(priority, n.getPriority());
            assertEquals(title, n.getTitle());
            assertEquals(message, n.getMessage());
            assertFalse(n.isRead());
        }
        checkRecipient(saved, prefecture, NotificationRecipientType.PREFECTURE, NotificationTargetType.TRIP, trip);
        if (includeDriver) checkRecipient(saved, driver.id(), NotificationRecipientType.DRIVER, NotificationTargetType.TRIP, trip);
        if (includeStudent) checkRecipient(saved, student.id(), NotificationRecipientType.STUDENT, studentTarget, studentTargetId);
    }
    private void checkRecipient(List<NotificationEntity> saved, UUID id, NotificationRecipientType type, NotificationTargetType targetType, UUID targetId) {
        var n = saved.stream().filter(x -> id.equals(x.getRecipientId())).findFirst().orElseThrow();
        assertEquals(type, n.getRecipientType());
        assertEquals(targetType, n.getTargetType());
        assertEquals(targetId, n.getTargetId());
    }
    @Test void registersStarted() {
        service.registerTripStarted(new TripStartedNotificationEvent(trip, prefecture, "Rota A", driver, List.of(student)));
        check(NotificationType.TRIP_STARTED, NotificationPriority.MEDIUM, "Viagem iniciada", "O motorista Carlos iniciou a viagem Rota A.", NotificationTargetType.TRIP, trip, true, true);
    }
    @Test void registersCancelled() {
        service.registerTripCancelled(new TripCancelledNotificationEvent(trip, prefecture, "Rota A", "Manutenção", driver, List.of(student)));
        check(NotificationType.TRIP_CANCELLED, NotificationPriority.HIGH, "Viagem cancelada", "O motorista Carlos cancelou a viagem Rota A. Motivo: Manutenção.", NotificationTargetType.TRIP, trip, true, true);
    }
    @Test void registersCancelledWithoutReason() {
        service.registerTripCancelled(new TripCancelledNotificationEvent(trip, prefecture, "Rota A", null, null, List.of(student)));
        check(NotificationType.TRIP_CANCELLED, NotificationPriority.HIGH, "Viagem cancelada", "O motorista cancelou a viagem Rota A. Motivo: Motivo não informado.", NotificationTargetType.TRIP, trip, true, false);
    }
    @Test void registersFinished() {
        service.registerTripFinished(new TripFinishedNotificationEvent(trip, prefecture, "Rota A", driver, List.of(student)));
        check(NotificationType.TRIP_FINISHED, NotificationPriority.MEDIUM, "Viagem finalizada", "A viagem Rota A foi finalizada.", NotificationTargetType.TRIP, trip, true, true);
    }
    @Test void registersJoined() {
        service.registerStudentJoined(new StudentJoinedTripNotificationEvent(trip, prefecture, "Rota A", driver, student));
        check(NotificationType.STUDENT_JOINED_TRIP, NotificationPriority.LOW, "Aluno entrou na viagem", "Ana entrou na viagem Rota A.", NotificationTargetType.TRIP, trip, false, true);
    }
    @Test void registersLeft() {
        service.registerStudentLeft(new StudentLeftTripNotificationEvent(trip, prefecture, "Rota A", driver, student));
        check(NotificationType.STUDENT_LEFT_TRIP, NotificationPriority.MEDIUM, "Aluno saiu da viagem", "Ana saiu da viagem Rota A.", NotificationTargetType.TRIP, trip, false, true);
    }
    @Test void registersBoardArrival() {
        service.registerBoardPointArrival(new BoardPointArrivalNotificationEvent(trip, prefecture, "Rota A", target, "Centro", false, driver, List.of(student)));
        check(NotificationType.BOARD_POINT_ARRIVAL, NotificationPriority.LOW, "Chegada ao ponto", "O motorista Carlos chegou ao ponto Centro.", NotificationTargetType.BOARD_POINT, target, true, true);
    }
    @Test void registersInstitutionArrival() {
        service.registerInstitutionArrival(new InstitutionArrivalNotificationEvent(trip, prefecture, "Rota A", target, "Escola", false, driver, List.of(student)));
        check(NotificationType.INSTITUTION_ARRIVAL, NotificationPriority.LOW, "Chegada à instituição", "O motorista Carlos chegou à instituição Escola.", NotificationTargetType.INSTITUTION, target, true, true);
    }
}
