package com.rota.facil.client.http.controllers;

import com.rota.facil.client.http.dto.response.osrm.DijkstraCoordinatesOSRMResponse;
import com.rota.facil.client.http.dto.response.osrm.WayPointsGeometriesOSRMResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

public interface OSRMHttpClient {
    @GetExchange("https://router.project-osrm.org/table/v1/driving/{coordinates}?annotations=distance,duration")
    DijkstraCoordinatesOSRMResponse fetchDijkstraTable(@PathVariable String coordinates);

    @GetExchange("https://router.project-osrm.org/route/v1/driving/{coordinates}?overview=full&geometries=geojson")
    WayPointsGeometriesOSRMResponse fetchWayPointsGeometries(@PathVariable String coordinates);
}
