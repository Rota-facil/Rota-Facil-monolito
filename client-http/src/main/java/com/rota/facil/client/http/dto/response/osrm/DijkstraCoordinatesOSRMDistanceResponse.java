package com.rota.facil.client.http.dto.response.osrm;

import java.util.List;

record DijkstraCoordinatesOSRMDistanceResponse(
        List<Integer> distance
) {
}
