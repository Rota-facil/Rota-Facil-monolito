package com.rota.facil.journey.business.helpers.routes;

import com.rota.facil.journey.http.exceptions.RouteNotFoundException;
import com.rota.facil.journey.persistence.entities.RouteEntity;
import com.rota.facil.journey.persistence.repositories.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FindRouteByIdAndPrefectureIdHelper {
    private final RouteRepository routeRepository;

    public RouteEntity execute(UUID routeId, UUID prefectureId) {
        RouteEntity route = this.routeRepository.findByIdAndPrefectureId(routeId, prefectureId);
        if (route == null) throw new RouteNotFoundException();
        return route;
    }
}
