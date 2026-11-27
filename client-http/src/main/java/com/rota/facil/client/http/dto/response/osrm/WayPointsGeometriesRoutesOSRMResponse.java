package com.rota.facil.client.http.dto.response.osrm;

public record WayPointsGeometriesRoutesOSRMResponse(
        WayPointsGeometriesRoutesGeometryOSRMResponse geometry,
        double distance,
        double duration
) {
}
