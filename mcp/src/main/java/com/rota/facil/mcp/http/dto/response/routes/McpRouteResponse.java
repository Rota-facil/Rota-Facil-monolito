package com.rota.facil.mcp.http.dto.response.routes;

import com.rota.facil.journey.domain.DaysOfWeek;
import com.rota.facil.journey.domain.Shift;
import com.rota.facil.journey.http.dto.response.routes.RouteBoardPointResponse;
import com.rota.facil.journey.http.dto.response.routes.RouteInstitutionResponse;
import com.rota.facil.journey.http.dto.response.routes.RouteVehiclesResponse;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public record McpRouteResponse(
        UUID id,
        String name,
        Shift shift,
        LocalTime going,
        LocalTime return_,
        LocalTime goingFinish,
        LocalTime returnFinish,
        UUID prefectureId,
        Set<DaysOfWeek> daysOfWeek,
        LocalDateTime createdAt,
        List<RouteVehiclesResponse> vehicles,
        List<RouteInstitutionResponse> institutions,
        List<RouteBoardPointResponse> boardPoints
) {
}
