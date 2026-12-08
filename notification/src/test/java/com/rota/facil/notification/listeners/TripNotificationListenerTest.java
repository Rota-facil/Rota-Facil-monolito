package com.rota.facil.notification.listeners;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import com.rota.facil.notification.business.NotificationService;
import com.rota.facil.messaging.events.internal.*;
import java.util.UUID;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class TripNotificationListenerTest {
    @Mock NotificationService service;
    @InjectMocks TripNotificationListener listener;

    @Test void shouldForwardTripStarted() {
        var trip = UUID.randomUUID();
        var prefecture = UUID.randomUUID();
        var driver = new NotificationRecipient(UUID.randomUUID(), "Motorista");
        var student = new NotificationRecipient(UUID.randomUUID(), "Aluno");
        var event = new TripStartedNotificationEvent(trip, prefecture, "Rota", driver, List.of(student));
        listener.onTripStarted(event);
        verify(service).registerTripStarted(event);
        verifyNoMoreInteractions(service);
    }

    @Test void shouldForwardTripCancelled() {
        var trip = UUID.randomUUID();
        var prefecture = UUID.randomUUID();
        var driver = new NotificationRecipient(UUID.randomUUID(), "Motorista");
        var student = new NotificationRecipient(UUID.randomUUID(), "Aluno");
        var event = new TripCancelledNotificationEvent(trip, prefecture, "Rota", "Motivo", driver, List.of(student));
        listener.onTripCancelled(event);
        verify(service).registerTripCancelled(event);
        verifyNoMoreInteractions(service);
    }

    @Test void shouldForwardTripFinished() {
        var trip = UUID.randomUUID();
        var prefecture = UUID.randomUUID();
        var driver = new NotificationRecipient(UUID.randomUUID(), "Motorista");
        var student = new NotificationRecipient(UUID.randomUUID(), "Aluno");
        var event = new TripFinishedNotificationEvent(trip, prefecture, "Rota", driver, List.of(student));
        listener.onTripFinished(event);
        verify(service).registerTripFinished(event);
        verifyNoMoreInteractions(service);
    }

    @Test void shouldForwardStudentJoined() {
        var trip = UUID.randomUUID();
        var prefecture = UUID.randomUUID();
        var driver = new NotificationRecipient(UUID.randomUUID(), "Motorista");
        var student = new NotificationRecipient(UUID.randomUUID(), "Aluno");
        var event = new StudentJoinedTripNotificationEvent(trip, prefecture, "Rota", driver, student);
        listener.onStudentJoined(event);
        verify(service).registerStudentJoined(event);
        verifyNoMoreInteractions(service);
    }

    @Test void shouldForwardStudentLeft() {
        var trip = UUID.randomUUID();
        var prefecture = UUID.randomUUID();
        var driver = new NotificationRecipient(UUID.randomUUID(), "Motorista");
        var student = new NotificationRecipient(UUID.randomUUID(), "Aluno");
        var event = new StudentLeftTripNotificationEvent(trip, prefecture, "Rota", driver, student);
        listener.onStudentLeft(event);
        verify(service).registerStudentLeft(event);
        verifyNoMoreInteractions(service);
    }

    @Test void shouldForwardBoardPointArrival() {
        var trip = UUID.randomUUID();
        var prefecture = UUID.randomUUID();
        var driver = new NotificationRecipient(UUID.randomUUID(), "Motorista");
        var student = new NotificationRecipient(UUID.randomUUID(), "Aluno");
        var event = new BoardPointArrivalNotificationEvent(trip, prefecture, "Rota", UUID.randomUUID(), "Ponto", false, driver, List.of(student));
        listener.onBoardPointArrival(event);
        verify(service).registerBoardPointArrival(event);
        verifyNoMoreInteractions(service);
    }

    @Test void shouldForwardInstitutionArrival() {
        var trip = UUID.randomUUID();
        var prefecture = UUID.randomUUID();
        var driver = new NotificationRecipient(UUID.randomUUID(), "Motorista");
        var student = new NotificationRecipient(UUID.randomUUID(), "Aluno");
        var event = new InstitutionArrivalNotificationEvent(trip, prefecture, "Rota", UUID.randomUUID(), "Instituição", false, driver, List.of(student));
        listener.onInstitutionArrival(event);
        verify(service).registerInstitutionArrival(event);
        verifyNoMoreInteractions(service);
    }
}
