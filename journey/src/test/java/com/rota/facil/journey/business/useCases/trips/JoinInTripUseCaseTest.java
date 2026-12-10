package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.messaging.send.StudentJoinedTripNotificationEventSend;

import com.rota.facil.journey.business.helpers.trips.*;
import com.rota.facil.journey.domain.*;
import com.rota.facil.journey.http.dto.request.trips.JoinInTripRequest;
import com.rota.facil.journey.http.dto.response.trips.*;
import com.rota.facil.journey.http.exceptions.*;
import com.rota.facil.journey.persistence.entities.*;
import com.rota.facil.journey.persistence.mappers.*;
import com.rota.facil.journey.persistence.repositories.*;
import com.rota.facil.messaging.events.internal.*;
import com.rota.facil.places.persistence.entitites.*;
import com.rota.facil.places.http.exceptions.*;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
import com.rota.facil.vehicles.domain.VehicleStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JoinInTripUseCaseTest {
    @Mock TripRepository tripRepository;
    @Mock TripUserRepository tripUserRepository;
    @Mock TripUserMapper tripUserMapper;
    @Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;
@Mock private StudentJoinedTripNotificationEventSend studentJoinedTripNotificationEventSend;
    @Mock TripNotificationEventFactory tripNotificationEventFactory;
    @InjectMocks JoinInTripUseCase useCase;

    private static TripEntity trip(UserEntity user) {
        return TripEntity.builder().id(UUID.randomUUID()).name("Rota escolar")
                .prefectureId(user.getPrefecture().getId()).students(2L)
                .vehicle(VehicleEntity.builder().capacity(10L).build()).build();
    }
    private static JoinInTripRequest request() {
        return new JoinInTripRequest(UUID.randomUUID(), UUID.randomUUID(), true, false);
    }
    private void found(UserEntity user, TripEntity trip) {
        when(tripRepository.findByIdAndPrefectureIdForUpdate(trip.getId(), user.getPrefecture().getId())).thenReturn(Optional.of(trip));
    }
    @Test void shouldJoinTripAndPublishEvents() {
        var user = TripUseCaseFixture.user(Role.STUDENT);
        var trip = trip(user);
        var request = request();
        var point = BoardPointEntity.builder().id(request.boardPointId()).name("Ponto").build();
        var institution = InstitutionEntity.builder().id(request.institutionId()).name("Escola").build();
        var recipient = new NotificationRecipient(user.getId(), user.getName());
        var event = new StudentJoinedTripNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(), null, recipient);
        found(user, trip);
        when(tripUserRepository.countStudentsToGoTrip(trip.getId(), true, false)).thenReturn(2L);
        when(tripRepository.findBoardPointByIdAndBoardPointId(trip.getId(), point.getId())).thenReturn(Optional.of(point));
        when(tripRepository.findInstitutionByIdAndInstitutionId(trip.getId(), institution.getId())).thenReturn(Optional.of(institution));
        when(tripUserRepository.save(any(TripUserEntity.class))).thenAnswer(i -> i.getArgument(0));
        when(tripNotificationEventFactory.studentJoined(trip, recipient)).thenReturn(event);
        when(tripUserMapper.map(any(TripUserEntity.class))).thenAnswer(i -> {
            TripUserEntity t = i.getArgument(0);
            return new TripUserResponse(new TripUserUserResponse(t.getStudent().getId(), t.getStudent().getEmail()),
                    new TripUserInstitutionResponse(t.getInstitution().getId(), t.getInstitution().getName()),
                    new TripUserBoardPointResponse(t.getBoardPoint().getId(), t.getBoardPoint().getName()),
                    t.getPresence(), t.isGoing(), t.isReturn_());
        });
        var result = useCase.execute(trip.getId(), user, request);
        assertEquals(user.getId(), result.student().id());
        assertEquals(request.boardPointId(), result.boardPoint().id());
        assertEquals(request.institutionId(), result.institution().id());
        assertEquals(request.going(), result.going());
        assertEquals(request.return_(), result.return_());
        assertEquals(3L, trip.getStudents());
        var saved = ArgumentCaptor.forClass(TripUserEntity.class);
        verify(tripUserRepository).save(saved.capture());
        assertSame(user, saved.getValue().getStudent());
        assertSame(trip, saved.getValue().getTrip());
        assertSame(point, saved.getValue().getBoardPoint());
        assertSame(institution, saved.getValue().getInstitution());
        verify(tripRepository).save(trip);
        verify(tripNotificationEventFactory).studentJoined(trip, recipient);
        verify(studentJoinedTripNotificationEventSend).execute(event);
        var audit = ArgumentCaptor.forClass(AuditEventRequestedEvent.class);
        verify(auditEventRequestedEventSend).execute(audit.capture());
        assertEquals("STUDENT_JOINED_TRIP", audit.getValue().action());
        assertEquals(user.getId(), audit.getValue().actorId());
        assertEquals(trip.getId(), audit.getValue().resourceId());
        assertEquals(Map.of("going", true, "return", false), audit.getValue().afterData());
    }
    @Test void shouldRejectRequestWithoutOrientation() {
        var user = TripUseCaseFixture.user(Role.STUDENT);
        assertThrows(InvalidTripGoingReturnException.class, () -> useCase.execute(UUID.randomUUID(), user,
                new JoinInTripRequest(UUID.randomUUID(), UUID.randomUUID(), false, false)));
        verifyNoInteractions(tripRepository, tripUserRepository, tripUserMapper, auditEventRequestedEventSend, studentJoinedTripNotificationEventSend, tripNotificationEventFactory);
    }
    @Test void shouldRejectMissingTrip() {
        var user = TripUseCaseFixture.user(Role.STUDENT);
        var id = UUID.randomUUID();
        when(tripRepository.findByIdAndPrefectureIdForUpdate(id, user.getPrefecture().getId())).thenReturn(Optional.empty());
        assertThrows(TripNotFoundException.class, () -> useCase.execute(id, user, request()));
        verifyNoInteractions(tripUserRepository, tripUserMapper, auditEventRequestedEventSend, studentJoinedTripNotificationEventSend, tripNotificationEventFactory);
    }
    @Test void shouldRejectExistingStudent() {
        var user = TripUseCaseFixture.user(Role.STUDENT);
        var trip = trip(user);
        found(user, trip);
        when(tripUserRepository.findByTripIdAndUserId(trip.getId(), user.getId())).thenReturn(Optional.of(TripUserEntity.builder().build()));
        assertThrows(StudentAlreadyInTripException.class, () -> useCase.execute(trip.getId(), user, request()));
        verifyNoWrites(trip);
    }
    @Test void shouldRejectGoingAfterStart() {
        var user = TripUseCaseFixture.user(Role.STUDENT);
        var trip = trip(user);
        trip.setActualStatus(Progress.STARTED);
        found(user, trip);
        assertThrows(NotAllowedJoinTripException.class, () -> useCase.execute(trip.getId(), user, request()));
        verifyNoWrites(trip);
    }
    @Test void shouldRejectFullVehicle() {
        var user = TripUseCaseFixture.user(Role.STUDENT);
        var trip = trip(user);
        found(user, trip);
        when(tripUserRepository.countStudentsToGoTrip(trip.getId(), true, false)).thenReturn(10L);
        assertThrows(MaxCapacityLimitedException.class, () -> useCase.execute(trip.getId(), user, request()));
        verifyNoWrites(trip);
    }
    @Test void shouldRejectMissingBoardPoint() {
        var user = TripUseCaseFixture.user(Role.STUDENT);
        var trip = trip(user);
        var request = request();
        found(user, trip);
        when(tripRepository.findBoardPointByIdAndBoardPointId(trip.getId(), request.boardPointId())).thenReturn(Optional.empty());
        assertThrows(BoardPointNotFoundException.class, () -> useCase.execute(trip.getId(), user, request));
        verifyNoWrites(trip);
    }
    @Test void shouldRejectMissingInstitution() {
        var user = TripUseCaseFixture.user(Role.STUDENT);
        var trip = trip(user);
        var request = request();
        found(user, trip);
        when(tripRepository.findBoardPointByIdAndBoardPointId(trip.getId(), request.boardPointId())).thenReturn(Optional.of(BoardPointEntity.builder().build()));
        when(tripRepository.findInstitutionByIdAndInstitutionId(trip.getId(), request.institutionId())).thenReturn(Optional.empty());
        assertThrows(InstitutionNotFoundException.class, () -> useCase.execute(trip.getId(), user, request));
        verifyNoWrites(trip);
    }
    private void verifyNoWrites(TripEntity trip) {
        assertEquals(2L, trip.getStudents());
        verify(tripRepository, never()).save(any());
        verify(tripUserRepository, never()).save(any());
        verifyNoInteractions(tripUserMapper, auditEventRequestedEventSend, studentJoinedTripNotificationEventSend, tripNotificationEventFactory);
    }
}
