package com.rota.facil.vehicles.business.helpers;

import com.rota.facil.vehicles.http.exceptions.VehicleNotFoundException;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FindVehicleByPlateHelper {
    private final VehicleRepository vehicleRepository;

    public VehicleEntity execute(String plate, UUID prefectureId) {
        return vehicleRepository.findByPlateIgnoreCaseAndPrefectureIdAndActiveTrue(plate, prefectureId)
                .orElseThrow(() -> new VehicleNotFoundException("Veículo não foi encontrado"));
    }
}
