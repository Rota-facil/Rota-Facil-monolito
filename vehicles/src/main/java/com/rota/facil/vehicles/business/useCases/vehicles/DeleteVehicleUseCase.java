package com.rota.facil.vehicles.business.useCases.vehicles;

import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.helpers.FindAnyVehicleByIdHelper;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
import com.rota.facil.messaging.events.internal.VehicleDeletedEvent;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class DeleteVehicleUseCase {
    private final FindAnyVehicleByIdHelper findAnyVehicleByIdHelper;
    private final VehicleRepository vehicleRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void execute(UUID vehicleId, UserEntity currentUser) {
        VehicleEntity vehicle = findAnyVehicleByIdHelper.execute(vehicleId, currentUser.getPrefecture().getId());

        vehicle.deactivate();
        vehicleRepository.save(vehicle);
        eventPublisher.publishEvent(new VehicleDeletedEvent(vehicle.getId()));
        eventPublisher.publishEvent(new AuditEventRequestedEvent(
                "DELETE", "VEHICLE", vehicle.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                "Veículo desativado", java.util.Map.of("active", true),
                java.util.Map.of("active", false), java.util.List.of("active")
        ));
    }
}
