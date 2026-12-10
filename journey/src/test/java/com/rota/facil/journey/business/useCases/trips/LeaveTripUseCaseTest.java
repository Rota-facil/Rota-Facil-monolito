package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.messaging.send.StudentLeftTripNotificationEventSend;

import com.rota.facil.journey.business.helpers.trips.TripNotificationEventFactory;
import com.rota.facil.journey.domain.*;
import com.rota.facil.journey.http.exceptions.*;
import com.rota.facil.journey.persistence.entities.*;
import com.rota.facil.journey.persistence.repositories.*;
import com.rota.facil.messaging.events.internal.*;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveTripUseCaseTest {
    @Mock TripRepository tripRepository;
    @Mock TripUserRepository tripUserRepository;
    @Mock TripNotificationEventFactory factory;
    @Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;
@Mock private StudentLeftTripNotificationEventSend studentLeftTripNotificationEventSend;
    @InjectMocks LeaveTripUseCase useCase;

    @Test void shouldRemoveStudentBeforeDeparture() { verifyDeparture(Progress.NOT_STARTED, true); }
    @Test void shouldMarkStudentAbsentAfterDeparture() { verifyDeparture(Progress.STARTED, false); }

    private void verifyDeparture(Progress status, boolean remove) {
        UserEntity user = TripUseCaseFixture.user(Role.STUDENT);
        UUID prefectureId = user.getPrefecture().getId();
        TripEntity trip = TripEntity.builder().id(UUID.randomUUID()).name("Rota escolar").prefectureId(prefectureId).students(2L).actualStatus(status).build();
        TripUserEntity enrollment = TripUserEntity.builder().trip(trip).student(user).build();
        NotificationRecipient recipient = new NotificationRecipient(user.getId(), user.getName());
        var notification = new StudentLeftTripNotificationEvent(trip.getId(), prefectureId, trip.getName(), null, recipient);
        when(tripRepository.findByIdAndPrefectureIdForUpdate(trip.getId(), prefectureId)).thenReturn(Optional.of(trip));
        when(tripUserRepository.findByTripIdAndUserId(trip.getId(), user.getId())).thenReturn(Optional.of(enrollment));
        when(factory.studentLeft(trip, recipient)).thenReturn(notification);
        useCase.execute(trip.getId(), user);
        if (remove) {
            assertEquals(1L, trip.getStudents());
            verify(tripUserRepository).delete(enrollment);
            verify(tripRepository).save(trip);
            verify(tripUserRepository, never()).save(any());
        } else {
            assertEquals(2L, trip.getStudents());
            assertEquals(Presence.ABSENT, enrollment.getPresence());
            verify(tripUserRepository).save(enrollment);
            verify(tripUserRepository, never()).delete(any());
            verify(tripRepository, never()).save(any());
        }
        verify(factory).studentLeft(trip, recipient);
        verify(studentLeftTripNotificationEventSend).execute(notification);
        var audit = ArgumentCaptor.forClass(AuditEventRequestedEvent.class);
        verify(auditEventRequestedEventSend).execute(audit.capture());
        assertEquals("STUDENT_LEFT_TRIP", audit.getValue().action());
        assertEquals(trip.getId(), audit.getValue().resourceId());
        assertTrue(audit.getValue().description().contains(trip.getName()));
        assertTrue(audit.getValue().description().contains(remove ? "Inscrição removida" : "Presença marcada como falta"));
        assertEquals(Map.of("presence", remove ? "REMOVED" : "ABSENT"), audit.getValue().afterData());
        verifyNoMoreInteractions(auditEventRequestedEventSend, studentLeftTripNotificationEventSend);
    }

    @Test void shouldRejectMissingTrip() {
        var user = TripUseCaseFixture.user(Role.STUDENT);
        UUID id = UUID.randomUUID();
        when(tripRepository.findByIdAndPrefectureIdForUpdate(id, user.getPrefecture().getId())).thenReturn(Optional.empty());
        assertThrows(TripNotFoundException.class, () -> useCase.execute(id, user));
        verifyNoInteractions(tripUserRepository, factory, auditEventRequestedEventSend, studentLeftTripNotificationEventSend);
        verify(tripRepository, never()).save(any());
    }

    @Test void shouldRejectMissingEnrollment() {
        var user = TripUseCaseFixture.user(Role.STUDENT);
        var trip = TripEntity.builder().id(UUID.randomUUID()).build();
        when(tripRepository.findByIdAndPrefectureIdForUpdate(trip.getId(), user.getPrefecture().getId())).thenReturn(Optional.of(trip));
        when(tripUserRepository.findByTripIdAndUserId(trip.getId(), user.getId())).thenReturn(Optional.empty());
        assertThrows(TripUserNotFoundExeption.class, () -> useCase.execute(trip.getId(), user));
        verify(tripRepository, never()).save(any());
        verify(tripUserRepository, never()).delete(any());
        verify(tripUserRepository, never()).save(any());
        verifyNoInteractions(factory, auditEventRequestedEventSend, studentLeftTripNotificationEventSend);
    }
}
