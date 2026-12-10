package com.rota.facil.journey.business.helpers.trips;

import com.rota.facil.journey.http.exceptions.TripNotFoundException;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FindTripByIdAndPrefectureHelper {
    private final TripRepository tripRepository;

    public TripEntity execute(UUID tripId, UUID prefectureId) {
        return this.tripRepository.findTripByIdAndPrefectureId(tripId, prefectureId)
                .orElseThrow(TripNotFoundException::new);
    }

    public TripEntity executeForUpdate(UUID tripId, UUID prefectureId) {
        return this.tripRepository.findByIdAndPrefectureIdForUpdate(tripId, prefectureId)
                .orElseThrow(TripNotFoundException::new);
    }
}
