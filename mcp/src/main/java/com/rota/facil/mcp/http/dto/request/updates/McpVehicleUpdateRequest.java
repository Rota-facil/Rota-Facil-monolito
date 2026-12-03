package com.rota.facil.mcp.http.dto.request.updates;

import com.rota.facil.vehicles.domain.VehicleStatus;
import java.util.UUID;

public record McpVehicleUpdateRequest(UUID driverId, Long capacity, String plate, VehicleStatus status) {
}
