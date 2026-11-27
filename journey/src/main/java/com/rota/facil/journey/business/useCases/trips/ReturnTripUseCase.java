package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.journey.business.helpers.trips.*;
import com.rota.facil.journey.domain.Delay;
import com.rota.facil.journey.domain.Progress;
import com.rota.facil.journey.domain.TripOrientation;
import com.rota.facil.journey.http.exceptions.TripCannotBeReturnInit;
import com.rota.facil.journey.http.dto.response.trips.TripResponse;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.entities.TripStatusEntity;
import com.rota.facil.journey.persistence.mappers.TripMapper;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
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
    private final GeneratePathTripNearestNeighborHelper generatePathTripNearestNeighborHelper;
    private final FindTripByIdAndPrefectureHelper findTripByIdAndPrefectureHelper;
    private final RegisterIgnoredBoardPointsHelper registerIgnoredBoardPointsHelper;
    private final RegisterIgnoredInstitutionsHelper registerIgnoredInstitutionsHelper;
    private final TripRepository tripRepository;
    private final TripMapper tripMapper;

    @Transactional
    public TripResponse execute(UserEntity currentUser, UUID tripId) {
        TripEntity tripFound = this.findTripByIdAndPrefectureHelper.execute(tripId, currentUser.getPrefecture().getId());

        if (!Progress.RETURN_FINISHED.equals(tripFound.getActualStatus())) throw new TripCannotBeReturnInit("Para iniciar a volta, a ida deve ser finalizada");

        Delay delay = this.calculateDelayHelper.execute(tripFound.getRoute().getReturn_(), LocalTime.now());
        tripFound.addNewStatus(Progress.RETURN_STARTED, delay);
        tripFound.setActualStatus(Progress.RETURN_STARTED);

        List<BoardPointEntity> boardPointsToBeVisitInGoing = this.registerIgnoredBoardPointsHelper.execute(tripFound, TripOrientation.RETURN);
        List<InstitutionEntity> institutionsToBeVisitInGoing = this.registerIgnoredInstitutionsHelper.execute(tripFound, TripOrientation.RETURN);

        this.generatePathTripNearestNeighborHelper.execute(institutionsToBeVisitInGoing, boardPointsToBeVisitInGoing, tripFound);

        return this.tripMapper.map(this.tripRepository.save(tripFound));
    }
}
