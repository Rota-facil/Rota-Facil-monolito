package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.messaging.send.TripStartedEventSend;
import com.rota.facil.messaging.send.TripStartedNotificationEventSend;
import com.rota.facil.journey.business.helpers.trips.*;
import com.rota.facil.journey.domain.Delay;
import com.rota.facil.journey.domain.Progress;
import com.rota.facil.journey.domain.TripOrientation;
import com.rota.facil.journey.http.dto.response.trips.VehicleCoordinateRequest;
import com.rota.facil.journey.http.exceptions.TripCannotBeStartedException;
import com.rota.facil.journey.http.dto.response.trips.TripResponse;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.mappers.TripMapper;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.journey.persistence.repositories.TripUserRepository;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.vehicles.domain.VehicleStatus;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class InitTripUseCase {
    private final ValidateTripStartAccessHelper validateTripStartAccessHelper;
    private final GeneratePathTripNearestNeighborHelper generatePathTripNearestNeighborHelper;
    private final CalculateDelayHelper calculateDelayHelper;
    private final FindTripByIdAndPrefectureHelper findTripByIdAndPrefectureHelper;
    private final RegisterIgnoredBoardPointsHelper registerIgnoredBoardPointsHelper;
    private final RegisterIgnoredInstitutionsHelper registerIgnoredInstitutionsHelper;
    private final UserRepository userRepository;
    private final TripUserRepository tripUserRepository;
    private final TripRepository tripRepository;
    private final VehicleRepository vehicleRepository;
    private final TripMapper tripMapper;
    private final TripNotificationEventFactory tripNotificationEventFactory;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;
    private final TripStartedEventSend tripStartedEventSend;
    private final TripStartedNotificationEventSend tripStartedNotificationEventSend;

    @Transactional
    public TripResponse execute(UserEntity currentUser, UUID tripId, VehicleCoordinateRequest request) {
        TripEntity trip = findTripByIdAndPrefectureHelper.executeForUpdate(tripId, currentUser.getPrefecture().getId());

        validateTripStartAccessHelper.execute(trip, currentUser);
        if (!Progress.NOT_STARTED.equals(trip.getActualStatus())) throw new TripCannotBeStartedException("A ida só pode ser iniciada quando a viagem ainda não foi iniciada");
        if (!tripUserRepository.existsByTripIdAndGoingTrue(tripId)) throw new TripCannotBeStartedException("A ida precisa ter ao menos um aluno inscrito");

        Delay delay = this.calculateDelayHelper.execute(trip.getRoute().getGoing(), LocalTime.now());
        trip.addNewStatus(Progress.STARTED, delay);
        trip.getVehicle().setStatus(VehicleStatus.OPERATION);
        trip.updateCoordinates(request.latitude(), request.longitude());

        List<BoardPointEntity> boardPointsToBeVisitInGoing = this.registerIgnoredBoardPointsHelper.execute(trip, TripOrientation.GOING);
        List< InstitutionEntity> institutionsToBeVisitInGoing = this.registerIgnoredInstitutionsHelper.execute(trip, TripOrientation.GOING);

        this.generatePathTripNearestNeighborHelper.execute(institutionsToBeVisitInGoing, boardPointsToBeVisitInGoing, trip, TripOrientation.GOING);

        this.vehicleRepository.save(trip.getVehicle());
        this.userRepository.save(currentUser);
        TripEntity savedTrip = tripRepository.save(trip);
        tripStartedEventSend.execute(this.tripNotificationEventFactory.started(savedTrip));
        tripStartedNotificationEventSend.execute(this.tripNotificationEventFactory.startedNotification(savedTrip));
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "TRIP_STARTED", "TRIP", savedTrip.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "iniciou a ida da viagem", savedTrip.getName(), savedTrip.getId()), java.util.Map.of("status", "NOT_STARTED"),
                java.util.Map.of("status", "STARTED"), java.util.List.of("status")
        ));
        return tripMapper.map(savedTrip);
    }

}
