package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.journey.business.helpers.trips.FindTripByIdAndPrefectureHelper;
import com.rota.facil.journey.http.dto.response.trips.TripResponseWithDetailsResponse;
import com.rota.facil.journey.persistence.mappers.TripMapper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class fetchTripWithDetailsUseCase {
    private final FindTripByIdAndPrefectureHelper findTripByIdAndPrefectureHelper;
    private final TripMapper tripMapper;

    @Transactional(readOnly = true)
    public TripResponseWithDetailsResponse execute(UserEntity currentUser, UUID tripId) {
        return this.tripMapper.mapWithDetails(
                this.findTripByIdAndPrefectureHelper.execute(tripId, currentUser.getPrefecture().getId())
        );
    }
}
