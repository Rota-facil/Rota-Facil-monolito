package com.rota.facil.mcp.http.dto.request.trips;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record McpCreateTripRequest(
        String name,

        @NotNull(message = "Rota é obrigatória")
        UUID routeId,

        @NotNull(message = "Veículo é obrigatório")
        UUID vehicleId
) {
}
