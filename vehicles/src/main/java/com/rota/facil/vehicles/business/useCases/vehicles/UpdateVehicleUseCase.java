package com.rota.facil.vehicles.business.useCases.vehicles;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.helpers.FindDriverForVehicleUpdateHelper;
import com.rota.facil.vehicles.business.helpers.FindVehicleByIdHelper;
import com.rota.facil.vehicles.domain.UpdateVehicleData;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import com.rota.facil.vehicles.http.dto.request.vehicles.UpdateVehicleRequest;
import com.rota.facil.vehicles.http.dto.response.vehicles.UpdateVehicleResponse;
import com.rota.facil.vehicles.persistence.mappers.VehicleMapper;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class UpdateVehicleUseCase {
    private final FindVehicleByIdHelper findVehicleByIdHelper;
    private final FindDriverForVehicleUpdateHelper findDriverForVehicleUpdateHelper;
    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

    @Transactional
    public UpdateVehicleResponse execute(UUID vehicleId, UpdateVehicleRequest request, UserEntity currentUser) {
        VehicleEntity vehicle = findVehicleByIdHelper.execute(vehicleId, currentUser.getPrefecture().getId());
        UserEntity driver = findDriverForVehicleUpdateHelper.execute(request.driverId(), currentUser.getPrefecture().getId(), vehicle);

        UpdateVehicleData updateData = vehicleMapper.map(request, driver);
        var before = auditData(vehicle);
        String actorName = currentUser.getName();

        vehicle.update(updateData);

        VehicleEntity saved = vehicleRepository.save(vehicle);
        var after = auditData(saved);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "UPDATE", "VEHICLE", saved.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.updated(actorName, "o veículo de placa", (String) before.get("plate"), saved.getId(), before, after),
                before, after, AuditDetails.changedFields(before, after)
        ));
        return vehicleMapper.mapToUpdateResponse(saved);
    }

    private static java.util.Map<String, Object> auditData(VehicleEntity entity) {
        return AuditDetails.snapshot("plate", entity.getPlate(),
                "capacity", entity.getCapacity(),
                "status", entity.getStatus(),
                "driver", entity.getDriver() == null ? null : AuditDetails.snapshot("id", entity.getDriver().getId(), "name", entity.getDriver().getName()));
    }
}
