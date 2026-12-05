package com.rota.facil.journey.business.useCases.routes;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.journey.business.helpers.routes.FindRouteByNameHelper;
import com.rota.facil.journey.http.dto.response.routes.RouteResponse;
import com.rota.facil.journey.persistence.mappers.RouteMapper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class FetchRouteByNameUseCase {
    private final FindRouteByNameHelper findRouteByNameHelper;
    private final RouteMapper routeMapper;

    public RouteResponse execute(String name, UserEntity currentUser) {
        return this.routeMapper.map(
                this.findRouteByNameHelper.execute(name, currentUser.getPrefecture().getId())
        );
    }
}
