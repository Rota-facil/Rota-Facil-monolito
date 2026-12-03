package com.rota.facil.mcp.http.dto.response.trips;

import com.rota.facil.journey.domain.Shift;
import com.rota.facil.journey.http.dto.response.trips.TripRouteBoardPointResponse;
import com.rota.facil.journey.http.dto.response.trips.TripRouteInstitutionResponse;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record McpTripRouteResponse(
        UUID id,
        String name,
        Shift shift,
        LocalTime going,
        LocalTime return_,
        LocalTime goingFinish,
        LocalTime returnFinish,
        List<TripRouteInstitutionResponse> institutions,
        List<TripRouteBoardPointResponse> boardPoints
) {
}
