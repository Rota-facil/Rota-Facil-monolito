package com.rota.facil.journey.business.useCases.routes;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.journey.business.helpers.routes.FindRouteByIdAndPrefectureIdHelper;
import com.rota.facil.journey.http.dto.response.routes.RouteInterpretationResponse;
import com.rota.facil.journey.persistence.mappers.RouteInterpretationMapper;
import com.rota.facil.journey.persistence.repositories.RouteInterpretationRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class ListRouteInterpretationsUseCase {
    private final FindRouteByIdAndPrefectureIdHelper findRoute;
    private final RouteInterpretationRepository interpretationRepository;
    private final RouteInterpretationMapper interpretationMapper;

    public List<RouteInterpretationResponse> execute(UUID routeId, UserEntity currentUser) {
        findRoute.execute(routeId, currentUser.getPrefecture().getId());

        return interpretationRepository
                .findAllByRouteIdAndRoutePrefectureIdOrderByCreatedAtDesc(
                        routeId,
                        currentUser.getPrefecture().getId()
                )
                .stream()
                .map(interpretationMapper::map)
                .toList();
    }
}
