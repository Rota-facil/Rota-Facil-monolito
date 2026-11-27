package com.rota.facil.client.http.dto.response.osrm;

public record WayPointsGeometriesRoutesGeometryOSRMResponse(
        double[][] coordinates,
        String type
) {
}
