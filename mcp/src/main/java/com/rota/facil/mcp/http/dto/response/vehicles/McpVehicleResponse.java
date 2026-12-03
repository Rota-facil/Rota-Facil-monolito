package com.rota.facil.mcp.http.dto.response.vehicles;

import com.rota.facil.vehicles.domain.VehicleStatus;
import com.rota.facil.vehicles.domain.VehicleType;
import com.rota.facil.vehicles.http.dto.response.vehicles.CreateVehicleUser;

import java.util.UUID;

public record McpVehicleResponse(
        UUID id,
        CreateVehicleUser driver,
        UUID prefectureId,
        Long capacity,
        String plate,
        boolean active,
        VehicleType vehicleType,
        VehicleStatus status,
        String createdAt
) {
}
