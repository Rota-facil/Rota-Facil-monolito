package com.rota.facil.mcp.http.dto.response.trips;

import java.time.LocalTime;
import java.util.UUID;

public record McpTripRouteInstitutionResponse(
        UUID id,
        String name,
        Double latitude,
        Double longitude,
        LocalTime institutionTimeGoing,
        LocalTime institutionTimeFinish
) {
}
