package com.rota.facil.journey.business.useCases.routes;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.journey.business.helpers.routes.FindRouteByIdAndPrefectureIdHelper;
import com.rota.facil.journey.http.exceptions.RouteNotFoundException;
import com.rota.facil.journey.persistence.entities.RouteInterpretationEntity;
import com.rota.facil.journey.persistence.repositories.RouteInterpretationRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class DeleteRouteInterpretationUseCase {
    private final FindRouteByIdAndPrefectureIdHelper findRoute;
    private final RouteInterpretationRepository interpretationRepository;

    public void execute(UUID routeId, UUID interpretationId, UserEntity currentUser) {
        findRoute.execute(routeId, currentUser.getPrefecture().getId());

        RouteInterpretationEntity interpretation = interpretationRepository
                .findById(interpretationId)
                .filter(item -> item.getRoute().getId().equals(routeId))
                .orElseThrow(() -> new RouteNotFoundException("Análise da rota não foi encontrada"));

        interpretationRepository.delete(interpretation);
    }
}
