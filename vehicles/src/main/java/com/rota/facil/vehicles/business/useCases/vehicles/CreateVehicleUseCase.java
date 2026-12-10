package com.rota.facil.vehicles.business.useCases.vehicles;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.users.http.exceptions.UserNotFoundExceptions;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import com.rota.facil.vehicles.http.dto.request.vehicles.CreateVehicleRequest;
import com.rota.facil.vehicles.http.dto.response.vehicles.CreateVehicleResponse;
import com.rota.facil.vehicles.persistence.mappers.VehicleMapper;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;

@UseCase
@RequiredArgsConstructor
public class CreateVehicleUseCase {
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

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

        VehicleEntity saved = this.vehicleRepository.save(preSaved);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "CREATE", "VEHICLE", saved.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "criou o veículo de placa", saved.getPlate(), saved.getId()), java.util.Map.of(), AuditDetails.snapshot("plate", saved.getPlate(), "active", saved.isActive()),
                java.util.List.of("plate", "active")
        ));
        return this.vehicleMapper.map(saved);
    }
}
