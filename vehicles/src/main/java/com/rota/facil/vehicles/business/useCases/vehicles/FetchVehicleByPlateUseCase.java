package com.rota.facil.vehicles.business.useCases.vehicles;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.helpers.FindVehicleByPlateHelper;
import com.rota.facil.vehicles.http.dto.response.vehicles.FetchVehicleResponse;
import com.rota.facil.vehicles.persistence.mappers.VehicleMapper;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class FetchVehicleByPlateUseCase {
    private final FindVehicleByPlateHelper findVehicleByPlateHelper;
    private final VehicleMapper vehicleMapper;

    public FetchVehicleResponse execute(String plate, UserEntity currentUser) {
        return vehicleMapper.mapToFetchResponse(
                findVehicleByPlateHelper.execute(plate, currentUser.getPrefecture().getId())
        );
    }
}
