package com.rota.facil.mcp.http.dto.response.trips;

import com.rota.facil.journey.http.dto.response.trips.TripDriverResponse;

import java.util.UUID;

public record McpTripVehicleResponse(
        UUID id,
        String plate,
        Long capacity,
        UUID prefectureId,
        McpTripDriverResponse driver
) {
}
