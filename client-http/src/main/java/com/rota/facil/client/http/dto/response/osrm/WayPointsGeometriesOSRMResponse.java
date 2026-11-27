package com.rota.facil.client.http.dto.response.osrm;

import java.util.List;

public record WayPointsGeometriesOSRMResponse(
        String code,
        List<WayPointsGeometriesRoutesOSRMResponse> routes

) {
}
