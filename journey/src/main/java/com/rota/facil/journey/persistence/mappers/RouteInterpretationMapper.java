package com.rota.facil.journey.persistence.mappers;

import com.rota.facil.journey.http.dto.response.routes.RouteInterpretationResponse;
import com.rota.facil.journey.persistence.entities.RouteInterpretationEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RouteInterpretationMapper {
    @Mapping(target = "routeId", source = "route.id")
    @Mapping(target = "routeInterpretation", source = "interpretation")
    RouteInterpretationResponse map(RouteInterpretationEntity entity);
}
