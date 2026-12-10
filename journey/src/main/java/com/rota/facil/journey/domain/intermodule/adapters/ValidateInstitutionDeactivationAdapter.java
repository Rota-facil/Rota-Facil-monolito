package com.rota.facil.journey.domain.intermodule.adapters;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.journey.http.exceptions.InstitutionInActiveTripException;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.places.domain.intermodule.ports.journey.ValidateInstitutionDeactivationPort;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class ValidateInstitutionDeactivationAdapter implements ValidateInstitutionDeactivationPort {
    private final TripRepository tripRepository;

    @Override
    public void execute(UUID institutionId) {
        if (tripRepository.existsInProgressTripByInstitutionId(institutionId)) {
            throw new InstitutionInActiveTripException();
        }
    }
}
