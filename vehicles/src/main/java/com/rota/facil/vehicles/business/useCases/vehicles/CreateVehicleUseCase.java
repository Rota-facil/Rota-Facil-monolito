package com.rota.facil.vehicles.business.useCases.vehicles;

import com.rota.facil.users.http.exceptions.UserNotFoundExceptions;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import com.rota.facil.vehicles.http.dto.request.vehicles.CreateVehicleRequest;
import com.rota.facil.vehicles.http.dto.response.vehicles.CreateVehicleResponse;
import com.rota.facil.vehicles.persistence.mappers.VehicleMapper;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;

@UseCase
@RequiredArgsConstructor
public class CreateVehicleUseCase {
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;

    public CreateVehicleResponse execute(CreateVehicleRequest request, UserEntity currentUser) {
        VehicleEntity preSaved = this.vehicleMapper.map(request);
        preSaved.setVehicleType(request.vehicleType());
        preSaved.setPrefectureId(currentUser.getPrefecture().getId());

        if (request.driverId() != null) {
            UserEntity driverFound = this.userRepository.findDriverByIdAndPrefectureIdActive(request.driverId(), currentUser.getPrefecture().getId())
                    .orElseThrow(UserNotFoundExceptions::new);

            this.vehicleRepository.removeDriverFromVehicle(driverFound.getId());

            preSaved.setDriver(driverFound);
        }

        return this.vehicleMapper.map(this.vehicleRepository.save(preSaved));
    }
}
