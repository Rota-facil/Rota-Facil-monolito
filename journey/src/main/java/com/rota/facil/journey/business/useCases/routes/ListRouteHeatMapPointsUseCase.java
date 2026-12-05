package com.rota.facil.journey.business.useCases.routes;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.client.http.dto.request.heatMaps.PointRequest;
import com.rota.facil.journey.http.exceptions.RouteNotFoundException;
import com.rota.facil.journey.persistence.repositories.RouteRepository;
import com.rota.facil.journey.persistence.repositories.TripUserRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class ListRouteHeatMapPointsUseCase {
    private final RouteRepository routeRepository;
    private final TripUserRepository tripUserRepository;

    public List<PointRequest> execute(UUID routeId, UserEntity currentUser) {
        if (routeRepository.findByIdAndPrefectureId(routeId, currentUser.getPrefecture().getId()) == null) {
            throw new RouteNotFoundException();
        }

        return tripUserRepository.findAllStudentsBoardPointsPointsSelectByRouteId(routeId);
    }
}
