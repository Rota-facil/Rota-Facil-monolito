package com.rota.facil.journey.business.helpers.trips;

import com.rota.facil.messaging.send.InstitutionArrivalNotificationEventSend;
import com.rota.facil.journey.domain.Delay;
import com.rota.facil.journey.domain.Progress;
import com.rota.facil.journey.persistence.entities.InstitutionRouteEntity;
import com.rota.facil.journey.persistence.entities.InstitutionVisitedEntity;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.repositories.*;
import com.rota.facil.places.http.exceptions.InstitutionNotFoundException;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class ProcessInstitutionArrivalHelper {
    private final CalculateDelayHelper calculateDelayHelper;
    private final InstitutionVisitedRepository institutionVisitedRepository;
    private final BoardPointVisitedRepository boardPointVisitedRepository;
    private final TripRepository tripRepository;
    private final TripUserRepository tripUserRepository;
    private final RouteRepository routeRepository;
    private final TripNotificationEventFactory tripNotificationEventFactory;
    private final InstitutionArrivalNotificationEventSend institutionArrivalNotificationEventSend;

    public void execute(TripEntity trip, InstitutionEntity institution, LocalDateTime arrivalDate) {
        boolean isGoing = trip.getActualStatus() == Progress.STARTED;
        boolean isReturn = trip.getActualStatus() == Progress.RETURN_STARTED;
        if (!isGoing && !isReturn) return;

        InstitutionVisitedEntity institutionVisited = this.institutionVisitedRepository.findByInstitutionIdAndTripId(institution.getId(), trip.getId())
                .orElseGet(
                        () -> InstitutionVisitedEntity.builder()
                                .institution(institution)
                                .trip(trip)
                                .build()
                );

        if (isGoing) this.processGoing(trip, institution, institutionVisited, arrivalDate);
        if (isReturn) this.processReturn(trip, institution, institutionVisited, arrivalDate);
    }

    private void processGoing(TripEntity trip, InstitutionEntity institution, InstitutionVisitedEntity institutionVisited, LocalDateTime arrivalDate) {
        if (trip.getIgnoredInstitutions().stream().anyMatch(place -> place.getId().equals(institution.getId()))) return;

        if (!institutionVisited.isGoing()) {
            institutionVisited.setGoing(true);
            institutionVisitedRepository.save(institutionVisited);
            InstitutionRouteEntity institutionRoute = routeRepository.findInstitutionByRouteIdAndInstitutionId(
                    trip.getRoute().getId(), institution.getId()).orElseThrow(InstitutionNotFoundException::new);
            Delay delay = calculateDelayHelper.execute(institutionRoute.getInstitutionTimeGoing(), arrivalDate.toLocalTime());
            trip.addNewStatus(Progress.INSTITUTION_ARRIVAL, institution.getName(), delay);
            tripRepository.save(trip);
            institutionArrivalNotificationEventSend.execute(tripNotificationEventFactory.institutionArrival(trip, institution, false));
        }

        if (!allRequiredStopsVisitedInGoing(trip)) return;


        Delay delayGoingFinish = this.calculateDelayHelper.execute(trip.getRoute().getGoingFinish(), arrivalDate.toLocalTime());
        trip.addNewStatus(Progress.STARTED_FINISHED, delayGoingFinish);
        tripUserRepository.setAbsentsGoingStudentsByTripId(trip.getId());
        this.tripRepository.save(trip);
    }

    private void processReturn(TripEntity trip, InstitutionEntity institution, InstitutionVisitedEntity institutionVisited, LocalDateTime arrivalDate) {
        if (institutionVisited.isReturn_() || trip.getIgnoredInstitutions().stream().anyMatch(place -> place.getId().equals(institution.getId()))) return;

        institutionVisited.setReturn_(true);
        this.institutionVisitedRepository.save(institutionVisited);

        InstitutionRouteEntity institutionRoute = routeRepository.findInstitutionByRouteIdAndInstitutionId(
                trip.getRoute().getId(), institution.getId()).orElseThrow(InstitutionNotFoundException::new);
        Delay delayReturn = this.calculateDelayHelper.execute(institutionRoute.getInstitutionTimeFinish(), arrivalDate.toLocalTime());
        trip.addNewStatus(Progress.INSTITUTION_ARRIVAL, institution.getName(), delayReturn);
        tripRepository.save(trip);
        institutionArrivalNotificationEventSend.execute(this.tripNotificationEventFactory.institutionArrival(trip, institution, true));
    }

    private boolean allRequiredStopsVisitedInGoing(TripEntity trip) {
        var visitedInstitutions = institutionVisitedRepository.findAllGoingByTripId(trip.getId()).stream()
                .map(visit -> visit.getInstitution().getId()).collect(java.util.stream.Collectors.toSet());
        var visitedBoardPoints = boardPointVisitedRepository.findAllGoingByTripId(trip.getId()).stream()
                .map(visit -> visit.getBoardPoint().getId()).collect(java.util.stream.Collectors.toSet());
        return trip.getRoute().getInstitutions().stream()
                .map(link -> link.getInstitution().getId())
                .filter(id -> trip.getIgnoredInstitutions().stream().noneMatch(place -> id.equals(place.getId())))
                .allMatch(visitedInstitutions::contains)
                && trip.getRoute().getBoardPoints().stream()
                .map(link -> link.getBoardPoint().getId())
                .filter(id -> trip.getIgnoredBoardPoints().stream().noneMatch(place -> id.equals(place.getId())))
                .allMatch(visitedBoardPoints::contains);
    }
}
