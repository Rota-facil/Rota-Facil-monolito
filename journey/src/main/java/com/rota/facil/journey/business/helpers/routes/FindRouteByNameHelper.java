package com.rota.facil.journey.business.helpers.routes;

import com.rota.facil.journey.http.exceptions.RouteNotFoundException;
import com.rota.facil.journey.persistence.entities.RouteEntity;
import com.rota.facil.journey.persistence.repositories.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FindRouteByNameHelper {
    private final RouteRepository routeRepository;

    public RouteEntity execute(String name, UUID prefectureId) {
        return this.routeRepository.findFirstByNameIgnoreCaseAndPrefectureIdAndActiveTrue(name, prefectureId)
                .orElseThrow(RouteNotFoundException::new);
    }
}
