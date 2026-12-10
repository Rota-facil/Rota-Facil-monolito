package com.rota.facil.journey.business.helpers.trips;

import com.rota.facil.messaging.send.InstitutionArrivalNotificationEventSend;

import com.rota.facil.journey.domain.*;
import com.rota.facil.journey.persistence.entities.*;
import com.rota.facil.journey.persistence.repositories.*;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import com.rota.facil.messaging.events.internal.InstitutionArrivalNotificationEvent;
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
class ProcessInstitutionArrivalHelperTest {
    @Mock InstitutionVisitedRepository institutionVisitedRepository;

    @Mock RouteRepository routeRepository;
    @Mock TripRepository tripRepository;
    @Mock TripUserRepository tripUserRepository;
    @Mock BoardPointVisitedRepository boardPointVisitedRepository;
    @Mock CalculateDelayHelper calculateDelayHelper;
    @Mock TripNotificationEventFactory tripNotificationEventFactory;
    @Mock private InstitutionArrivalNotificationEventSend institutionArrivalNotificationEventSend;
    @InjectMocks ProcessInstitutionArrivalHelper helper;

    private static final LocalDateTime ARRIVAL = LocalDateTime.of(2026, 12, 7, 8, 0);

    private static InstitutionEntity place() {
        return InstitutionEntity.builder().id(UUID.randomUUID()).name("Destino").build();
    }

    private static TripEntity trip(InstitutionEntity place) {
        var link = InstitutionRouteEntity.builder().institution(place).institutionTimeGoing(LocalTime.of(8, 0)).build();
        var route = RouteEntity.builder().id(UUID.randomUUID()).going(LocalTime.of(7, 0))
                .goingFinish(LocalTime.of(9, 0)).boardPoints(List.of()).institutions(List.of(link)).build();
        return TripEntity.builder().id(UUID.randomUUID()).name("Viagem").prefectureId(UUID.randomUUID())
                .actualStatus(Progress.STARTED).route(route).ignoredInstitutions(List.of()).build();
    }

    @Test
    void shouldRecordGoingArrivalAndPublishNotification() {
        var place = place();
        var trip = trip(place);
        var link = trip.getRoute().getInstitutions().getFirst();
        var arrival = ARRIVAL;
        var visited = InstitutionVisitedEntity.builder().trip(trip).institution(place).build();
        var event = new InstitutionArrivalNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(),
                place.getId(), place.getName(), false, null, List.of());
        when(institutionVisitedRepository.findByInstitutionIdAndTripId(place.getId(), trip.getId())).thenReturn(Optional.of(visited));
        when(institutionVisitedRepository.findAllGoingByTripId(trip.getId())).thenReturn(List.of());
        when(routeRepository.findInstitutionByRouteIdAndInstitutionId(trip.getRoute().getId(), place.getId())).thenReturn(Optional.of(link));
        when(calculateDelayHelper.execute(eq(link.getInstitutionTimeGoing()), any(LocalTime.class))).thenReturn(Delay.PUNCTUAL);
        when(tripNotificationEventFactory.institutionArrival(trip, place, false)).thenReturn(event);
        helper.execute(trip, place, arrival);
        assertTrue(visited.isGoing());
        assertFalse(visited.isReturn_());
        assertEquals(1, trip.getTripStatus().size());
        assertEquals(Progress.INSTITUTION_ARRIVAL, trip.getTripStatus().getFirst().getProgress());
        assertEquals(Delay.PUNCTUAL, trip.getTripStatus().getFirst().getDelay());
        verify(institutionVisitedRepository).save(visited);
        verify(tripRepository).save(trip);
        verify(institutionArrivalNotificationEventSend).execute(event);
    }

    @Test
    void shouldNotPersistArrivalBeforeStartingTrip() {
        var place = place();
        var trip = trip(place);
        trip.setActualStatus(Progress.NOT_STARTED);
        helper.execute(trip, place, ARRIVAL);
        assertNull(trip.getTripStatus());
        verifyNoInteractions(institutionVisitedRepository);
        verify(institutionVisitedRepository, never()).save(any());
        verifyNoInteractions(tripRepository, institutionArrivalNotificationEventSend, tripNotificationEventFactory);
    }

    @Test
    void shouldNotProcessDuplicateGoingArrival() {
        var place = place();
        var trip = trip(place);
        var visited = InstitutionVisitedEntity.builder().trip(trip).institution(place).going(true).build();
        when(institutionVisitedRepository.findByInstitutionIdAndTripId(place.getId(), trip.getId())).thenReturn(Optional.of(visited));
        helper.execute(trip, place, ARRIVAL);
        assertTrue(visited.isGoing());
        assertNull(trip.getTripStatus());
        verify(institutionVisitedRepository, never()).save(any());
        verifyNoInteractions(tripRepository, institutionArrivalNotificationEventSend, tripNotificationEventFactory, calculateDelayHelper);
    }

    @Test void shouldFinishGoingAtInstitutionOnlyAfterRequiredBoardPointsWereVisited() {
        var place = place();
        var trip = trip(place);
        trip.setIgnoredBoardPoints(List.of());
        var point = com.rota.facil.places.persistence.entitites.BoardPointEntity.builder().id(UUID.randomUUID()).build();
        trip.getRoute().setBoardPoints(List.of(BoardPointRouteEntity.builder().boardPoint(point).build()));
        var visited = InstitutionVisitedEntity.builder().trip(trip).institution(place).going(true).build();
        when(institutionVisitedRepository.findByInstitutionIdAndTripId(place.getId(), trip.getId())).thenReturn(Optional.of(visited));
        when(institutionVisitedRepository.findAllGoingByTripId(trip.getId())).thenReturn(List.of(visited));

        helper.execute(trip, place, ARRIVAL);
        assertEquals(Progress.STARTED, trip.getActualStatus());
        verify(tripUserRepository, never()).setAbsentsGoingStudentsByTripId(any());

        when(boardPointVisitedRepository.findAllGoingByTripId(trip.getId())).thenReturn(List.of(
                BoardPointVisitedEntity.builder().boardPoint(point).going(true).build()));
        helper.execute(trip, place, ARRIVAL.plusHours(3));
        assertEquals(Progress.STARTED_FINISHED, trip.getActualStatus());
        assertEquals(List.of(Progress.STARTED_FINISHED), trip.getTripStatus().stream().map(TripStatusEntity::getProgress).toList());
        verify(tripUserRepository).setAbsentsGoingStudentsByTripId(trip.getId());
        verify(institutionVisitedRepository, never()).save(any());
        verifyNoInteractions(institutionArrivalNotificationEventSend);
    }

    @Test void shouldNotFinishGoingBasedOnEqualCountOfDifferentInstitutions() {
        var place = place();
        var trip = trip(place);
        var visited = InstitutionVisitedEntity.builder().institution(place).going(true).build();
        when(institutionVisitedRepository.findByInstitutionIdAndTripId(place.getId(), trip.getId())).thenReturn(Optional.of(visited));
        when(institutionVisitedRepository.findAllGoingByTripId(trip.getId())).thenReturn(List.of(
                InstitutionVisitedEntity.builder().institution(place()).going(true).build()));
        helper.execute(trip, place, ARRIVAL);
        assertEquals(Progress.STARTED, trip.getActualStatus());
        verifyNoInteractions(tripUserRepository);
    }

    @Test void shouldRegisterLateReturnAtInstitutionWithoutFinishingReturn() {
        var place = place();
        var trip = trip(place);
        trip.setActualStatus(Progress.RETURN_STARTED);
        var link = trip.getRoute().getInstitutions().getFirst();
        link.setInstitutionTimeFinish(LocalTime.of(16, 0));
        var arrival = ARRIVAL.withHour(19);
        when(routeRepository.findInstitutionByRouteIdAndInstitutionId(trip.getRoute().getId(), place.getId())).thenReturn(Optional.of(link));
        when(calculateDelayHelper.execute(link.getInstitutionTimeFinish(), arrival.toLocalTime())).thenReturn(Delay.LATE);
        helper.execute(trip, place, arrival);
        var captor = ArgumentCaptor.forClass(InstitutionVisitedEntity.class);
        verify(institutionVisitedRepository).save(captor.capture());
        assertTrue(captor.getValue().isReturn_());
        assertFalse(captor.getValue().isGoing());
        assertEquals(Progress.RETURN_STARTED, trip.getActualStatus());
        assertEquals(Delay.LATE, trip.getTripStatus().getFirst().getDelay());
        verifyNoInteractions(tripUserRepository);
    }

}
