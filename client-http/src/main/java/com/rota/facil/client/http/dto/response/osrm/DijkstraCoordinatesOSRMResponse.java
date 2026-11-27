package com.rota.facil.client.http.dto.response.osrm;

import java.util.List;

public record DijkstraCoordinatesOSRMResponse(
        String code,
        double[][] distances
) {
}
