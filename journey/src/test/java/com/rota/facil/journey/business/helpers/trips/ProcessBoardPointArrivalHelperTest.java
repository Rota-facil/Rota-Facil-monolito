package com.rota.facil.journey.business.helpers.trips;

import com.rota.facil.messaging.send.BoardPointArrivalNotificationEventSend;
import com.rota.facil.messaging.send.TripFinishedEventSend;
import com.rota.facil.messaging.send.TripFinishedNotificationEventSend;

import com.rota.facil.journey.domain.*;
import com.rota.facil.journey.persistence.entities.*;
import com.rota.facil.journey.persistence.repositories.*;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.messaging.events.internal.BoardPointArrivalNotificationEvent;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcessBoardPointArrivalHelperTest {
    @Mock BoardPointVisitedRepository boardPointVisitedRepository;
    @Mock InstitutionVisitedRepository institutionVisitedRepository;
    @Mock UserRepository userRepository;
    @Mock VehicleRepository vehicleRepository;
    @Mock TripStatusRepository tripStatusRepository;
    @Mock TripRepository tripRepository;
    @Mock TripUserRepository tripUserRepository;
    @Mock IsTimeInIntervalHelper isTimeInIntervalHelper;
    @Mock CalculateDelayHelper calculateDelayHelper;
    @Mock TripNotificationEventFactory tripNotificationEventFactory;
    @Mock private BoardPointArrivalNotificationEventSend boardPointArrivalNotificationEventSend;
@Mock private TripFinishedEventSend tripFinishedEventSend;
@Mock private TripFinishedNotificationEventSend tripFinishedNotificationEventSend;
    @InjectMocks ProcessBoardPointArrivalHelper helper;

    private static final LocalDateTime ARRIVAL = LocalDateTime.of(2026, 12, 7, 8, 0);

    private static BoardPointEntity place() {
        return BoardPointEntity.builder().id(UUID.randomUUID()).name("Destino").build();
    }

    private static TripEntity trip(BoardPointEntity place) {
        var link = BoardPointRouteEntity.builder().boardPoint(place).boardTimeGoing(LocalTime.of(8, 0)).build();
        var route = RouteEntity.builder().id(UUID.randomUUID()).going(LocalTime.of(7, 0))
                .goingFinish(LocalTime.of(9, 0)).boardPoints(List.of(link)).build();
        return TripEntity.builder().id(UUID.randomUUID()).name("Viagem").prefectureId(UUID.randomUUID())
                .route(route).ignoredBoardPoints(List.of()).build();
    }

    @Test
    void shouldRecordGoingArrivalAndPublishNotification() {
        var place = place();
        var trip = trip(place);
        var link = trip.getRoute().getBoardPoints().getFirst();
        var arrival = ARRIVAL;
        var visited = BoardPointVisitedEntity.builder().trip(trip).boardPoint(place).build();
        var event = new BoardPointArrivalNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(),
                place.getId(), place.getName(), false, null, List.of());
        when(isTimeInIntervalHelper.execute(arrival.toLocalTime(), trip.getRoute().getGoing(), trip.getRoute().getGoingFinish())).thenReturn(true);
        when(boardPointVisitedRepository.findByBoardPointIdAndTripId(place.getId(), trip.getId())).thenReturn(Optional.of(visited));

        when(calculateDelayHelper.execute(link.getBoardTimeGoing(), arrival.toLocalTime())).thenReturn(Delay.PUNCTUAL);
        when(tripNotificationEventFactory.boardPointArrival(trip, place, false)).thenReturn(event);
        helper.execute(trip, place, arrival);
        assertTrue(visited.isGoing());
        assertFalse(visited.isReturn_());
        assertEquals(1, trip.getTripStatus().size());
        assertEquals(Progress.BOARD_POINT_ARRIVAL, trip.getTripStatus().getFirst().getProgress());
        assertEquals(Delay.PUNCTUAL, trip.getTripStatus().getFirst().getDelay());
        verify(boardPointVisitedRepository).save(visited);
        verify(tripRepository).save(trip);
        verify(boardPointArrivalNotificationEventSend).execute(event);
    }

    @Test
    void shouldNotPersistArrivalOutsideTravelInterval() {
        var place = place();
        var trip = trip(place);
        helper.execute(trip, place, ARRIVAL);
        assertNull(trip.getTripStatus());
        verifyNoInteractions(boardPointVisitedRepository, tripRepository, boardPointArrivalNotificationEventSend, tripFinishedEventSend, tripFinishedNotificationEventSend, tripNotificationEventFactory);
    }

    @Test
    void shouldNotProcessDuplicateGoingArrival() {
        var place = place();
        var trip = trip(place);
        var visited = BoardPointVisitedEntity.builder().trip(trip).boardPoint(place).going(true).build();
        when(isTimeInIntervalHelper.execute(ARRIVAL.toLocalTime(), trip.getRoute().getGoing(), trip.getRoute().getGoingFinish())).thenReturn(true);
        when(boardPointVisitedRepository.findByBoardPointIdAndTripId(place.getId(), trip.getId())).thenReturn(Optional.of(visited));
        helper.execute(trip, place, ARRIVAL);
        assertTrue(visited.isGoing());
        assertNull(trip.getTripStatus());
        verify(boardPointVisitedRepository, never()).save(any());
        verifyNoInteractions(tripRepository, boardPointArrivalNotificationEventSend, tripFinishedEventSend, tripFinishedNotificationEventSend, tripNotificationEventFactory, calculateDelayHelper);
    }
}
