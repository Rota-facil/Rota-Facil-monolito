package com.rota.facil.mcp.http.dto.request.vehicles;

import com.rota.facil.vehicles.domain.VehicleType;

public record McpVehicleRequest(
        Long capacity,
        String plate,
        VehicleType vehicleType
) {
}
