package com.rota.facil.mcp.http.dto.response.trips;

import com.rota.facil.journey.http.dto.response.trips.TripRouteResponse;
import com.rota.facil.journey.http.dto.response.trips.TripVehicleResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record McpTripResponse(
        UUID id,
        String name,
        String reasonOfCancellation,
        Long students,
        Double latitude,
        Double longitude,
        LocalDate createdAt,
        McpTripDriverResponse vehicle,
        TripRouteResponse route,
        String actualStatus,
        List<McpTripStatusResponse> tripStatus
) {
}
