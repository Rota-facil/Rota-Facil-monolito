package com.rota.facil.vehicles.business.useCases.vehicles;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.messaging.send.VehicleDeletedEventSend;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.helpers.FindAnyVehicleByIdHelper;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
import com.rota.facil.messaging.events.internal.VehicleDeletedEvent;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class DeleteVehicleUseCase {
    private final FindAnyVehicleByIdHelper findAnyVehicleByIdHelper;
    private final VehicleRepository vehicleRepository;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;
    private final VehicleDeletedEventSend vehicleDeletedEventSend;

    @Transactional
    public void execute(UUID vehicleId, UserEntity currentUser) {
        VehicleEntity vehicle = findAnyVehicleByIdHelper.execute(vehicleId, currentUser.getPrefecture().getId());

        boolean activeBefore = vehicle.isActive();
        vehicle.deactivate();
        vehicleRepository.save(vehicle);
        vehicleDeletedEventSend.execute(new VehicleDeletedEvent(vehicle.getId()));
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "DELETE", "VEHICLE", vehicle.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "desativou o veículo de placa", vehicle.getPlate(), vehicle.getId()), java.util.Map.of("active", activeBefore),
                java.util.Map.of("active", false), java.util.List.of("active")
        ));
    }
}
