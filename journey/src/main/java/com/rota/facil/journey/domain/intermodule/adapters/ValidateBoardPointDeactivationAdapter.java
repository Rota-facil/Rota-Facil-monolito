package com.rota.facil.journey.domain.intermodule.adapters;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.journey.http.exceptions.BoardPointInActiveTripException;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.places.domain.intermodule.ports.journey.ValidateBoardPointDeactivationPort;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class ValidateBoardPointDeactivationAdapter implements ValidateBoardPointDeactivationPort {
    private final TripRepository tripRepository;

    @Override
    public void execute(UUID boardPointId) {
        if (tripRepository.existsInProgressTripByBoardPointId(boardPointId)) {
            throw new BoardPointInActiveTripException();
        }
    }
}
