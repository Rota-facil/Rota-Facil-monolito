package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.messaging.send.TripStartedEventSend;
import com.rota.facil.messaging.send.TripStartedNotificationEventSend;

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
class InitTripUseCaseTest {
    @Mock ValidateTripStartAccessHelper validateTripStartAccessHelper;
    @Mock GeneratePathTripNearestNeighborHelper generatePathTripNearestNeighborHelper;
    @Mock CalculateDelayHelper calculateDelayHelper;
    @Mock FindTripByIdAndPrefectureHelper findTripByIdAndPrefectureHelper;
    @Mock RegisterIgnoredBoardPointsHelper registerIgnoredBoardPointsHelper;
    @Mock RegisterIgnoredInstitutionsHelper registerIgnoredInstitutionsHelper;
    @Mock UserRepository userRepository;
    @Mock TripUserRepository tripUserRepository;
    @Mock TripRepository tripRepository;
    @Mock VehicleRepository vehicleRepository;
    @Mock TripMapper tripMapper;
    @Mock TripNotificationEventFactory tripNotificationEventFactory;
    @Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;
@Mock private TripStartedEventSend tripStartedEventSend;
@Mock private TripStartedNotificationEventSend tripStartedNotificationEventSend;
    @InjectMocks InitTripUseCase useCase;

    @Test void shouldStartTripAndPublishEvents() {
        var user = TripUseCaseFixture.user(Role.DRIVER);
        var vehicle = VehicleEntity.builder().driver(user).build();
        var route = RouteEntity.builder().going(LocalTime.of(8, 0)).build();
        var trip = TripEntity.builder().id(UUID.randomUUID()).name("Rota escolar")
                .prefectureId(user.getPrefecture().getId()).vehicle(vehicle).route(route).build();
        var request = new VehicleCoordinateRequest(-6.1, -38.2);
        var emailEvent = new TripStartedEvent(trip.getId(), trip.getName(), List.of(), null);
        var notification = new TripStartedNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(),
                new NotificationRecipient(user.getId(), user.getName()), List.of());
        when(findTripByIdAndPrefectureHelper.executeForUpdate(trip.getId(), trip.getPrefectureId())).thenReturn(trip);
        when(tripUserRepository.existsByTripIdAndGoingTrue(trip.getId())).thenReturn(true);
        when(calculateDelayHelper.execute(eq(route.getGoing()), any(LocalTime.class))).thenReturn(Delay.PUNCTUAL);
        when(registerIgnoredBoardPointsHelper.execute(trip, TripOrientation.GOING)).thenReturn(List.of());
        when(registerIgnoredInstitutionsHelper.execute(trip, TripOrientation.GOING)).thenReturn(List.of());
        when(tripRepository.save(trip)).thenReturn(trip);
        when(tripNotificationEventFactory.started(trip)).thenReturn(emailEvent);
        when(tripNotificationEventFactory.startedNotification(trip)).thenReturn(notification);
        when(tripMapper.map(trip)).thenAnswer(i -> TripUseCaseFixture.response(trip));
        var result = useCase.execute(user, trip.getId(), request);
        assertEquals(trip.getId(), result.id());
        assertEquals(Progress.STARTED.name(), result.actualStatus());
        assertEquals(request.latitude(), result.latitude());
        assertEquals(request.longitude(), result.longitude());
        assertEquals(VehicleStatus.OPERATION, vehicle.getStatus());
        assertEquals(Delay.PUNCTUAL, trip.getTripStatus().getFirst().getDelay());
        verify(generatePathTripNearestNeighborHelper).execute(List.of(), List.of(), trip, TripOrientation.GOING);
        verify(validateTripStartAccessHelper).execute(trip, user);
        verify(vehicleRepository).save(vehicle);
        verify(userRepository).save(user);
        verify(tripRepository).save(trip);
        verify(tripNotificationEventFactory).started(trip);
        verify(tripNotificationEventFactory).startedNotification(trip);
        verify(tripStartedEventSend).execute(emailEvent);
        verify(tripStartedNotificationEventSend).execute(notification);
        var audit = ArgumentCaptor.forClass(AuditEventRequestedEvent.class);
        verify(auditEventRequestedEventSend).execute(audit.capture());
        assertEquals("TRIP_STARTED", audit.getValue().action());
        assertEquals(trip.getId(), audit.getValue().resourceId());
        assertEquals(user.getId(), audit.getValue().actorId());
        assertEquals(Map.of("status", "STARTED"), audit.getValue().afterData());
    }

    @Test void shouldRejectAlreadyStartedTrip() {
        var user = TripUseCaseFixture.user(Role.DRIVER);
        var trip = TripEntity.builder().id(UUID.randomUUID()).actualStatus(Progress.STARTED).build();
        when(findTripByIdAndPrefectureHelper.executeForUpdate(trip.getId(), user.getPrefecture().getId())).thenReturn(trip);
        assertThrows(TripCannotBeStartedException.class,
                () -> useCase.execute(user, trip.getId(), new VehicleCoordinateRequest(0.0, 0.0)));
        assertEquals(Progress.STARTED, trip.getActualStatus());
        verifyNoInteractions(calculateDelayHelper, tripRepository, vehicleRepository, userRepository,
                tripNotificationEventFactory, auditEventRequestedEventSend, tripStartedEventSend, tripStartedNotificationEventSend, tripMapper, generatePathTripNearestNeighborHelper);
    }

    @Test void shouldRejectGoingWithoutStudentsBeforeChangingState() {
        var user = TripUseCaseFixture.user(Role.DRIVER);
        var trip = TripEntity.builder().id(UUID.randomUUID()).build();
        when(findTripByIdAndPrefectureHelper.executeForUpdate(trip.getId(), user.getPrefecture().getId())).thenReturn(trip);
        assertThrows(TripCannotBeStartedException.class, () -> useCase.execute(user, trip.getId(), new VehicleCoordinateRequest(-6.1, -38.2)));
        assertEquals(Progress.NOT_STARTED, trip.getActualStatus());
        verifyNoInteractions(generatePathTripNearestNeighborHelper, tripRepository, tripStartedEventSend);
    }

}
