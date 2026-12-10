package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.journey.business.helpers.trips.*;
import com.rota.facil.journey.domain.Delay;
import com.rota.facil.journey.domain.Progress;
import com.rota.facil.journey.domain.TripOrientation;
import com.rota.facil.journey.http.exceptions.TripCannotBeReturnInit;
import com.rota.facil.journey.http.dto.response.trips.TripResponse;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.http.dto.response.trips.VehicleCoordinateRequest;
import com.rota.facil.journey.persistence.repositories.TripUserRepository;
import com.rota.facil.journey.persistence.mappers.TripMapper;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class ReturnTripUseCase {
    private final CalculateDelayHelper calculateDelayHelper;
    private final ValidateTripStartAccessHelper validateTripStartAccessHelper;
    private final TripUserRepository tripUserRepository;
    private final GeneratePathTripNearestNeighborHelper generatePathTripNearestNeighborHelper;
    private final FindTripByIdAndPrefectureHelper findTripByIdAndPrefectureHelper;
    private final RegisterIgnoredBoardPointsHelper registerIgnoredBoardPointsHelper;
    private final RegisterIgnoredInstitutionsHelper registerIgnoredInstitutionsHelper;
    private final TripRepository tripRepository;
    private final TripMapper tripMapper;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

    @Transactional
    public TripResponse execute(UserEntity currentUser, UUID tripId, VehicleCoordinateRequest request) {
        TripEntity tripFound = this.findTripByIdAndPrefectureHelper.executeForUpdate(tripId, currentUser.getPrefecture().getId());

        validateTripStartAccessHelper.execute(tripFound, currentUser);
        if (!Progress.STARTED_FINISHED.equals(tripFound.getActualStatus())) throw new TripCannotBeReturnInit("Para iniciar a volta, a ida deve ser finalizada");

        if (!tripUserRepository.existsReturningStudents(tripId)) throw new TripCannotBeReturnInit("A volta precisa ter ao menos um aluno inscrito");
        if (request != null) tripFound.updateCoordinates(request.latitude(), request.longitude());

        Delay delay = this.calculateDelayHelper.execute(tripFound.getRoute().getReturn_(), LocalTime.now());
        tripFound.addNewStatus(Progress.RETURN_STARTED, delay);
        tripFound.setActualStatus(Progress.RETURN_STARTED);

        List<BoardPointEntity> boardPointsToBeVisitInGoing = this.registerIgnoredBoardPointsHelper.execute(tripFound, TripOrientation.RETURN);
        List<InstitutionEntity> institutionsToBeVisitInGoing = this.registerIgnoredInstitutionsHelper.execute(tripFound, TripOrientation.RETURN);

        this.generatePathTripNearestNeighborHelper.execute(institutionsToBeVisitInGoing, boardPointsToBeVisitInGoing, tripFound, TripOrientation.RETURN);

        TripEntity savedTrip = this.tripRepository.save(tripFound);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "TRIP_RETURN_STARTED", "TRIP", savedTrip.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "iniciou a volta da viagem", savedTrip.getName(), savedTrip.getId()), java.util.Map.of("status", "STARTED_FINISHED"),
                java.util.Map.of("status", "RETURN_STARTED"), java.util.List.of("status")
        ));
        return this.tripMapper.map(savedTrip);
    }
}
