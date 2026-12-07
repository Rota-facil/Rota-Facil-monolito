package com.rota.facil.journey.persistence.mappers;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import com.rota.facil.journey.persistence.entities.RouteEntity;
import com.rota.facil.journey.persistence.entities.RouteInterpretationEntity;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class RouteInterpretationMapperTest {
    private final RouteInterpretationMapper mapper = Mappers.getMapper(RouteInterpretationMapper.class);
    @Test void shouldMapInterpretation() {
        var route = RouteEntity.builder().id(UUID.randomUUID()).build();
        var entity = RouteInterpretationEntity.builder().id(UUID.randomUUID()).route(route)
                .interpretation("Analise da rota").createdAt(LocalDateTime.of(2026,1,1,12,0)).build();
        var response = mapper.map(entity);
        assertEquals(entity.getId(), response.id());
        assertEquals(route.getId(), response.routeId());
        assertEquals(entity.getInterpretation(), response.routeInterpretation());
        assertEquals(entity.getCreatedAt(), response.createdAt());
    }
    @Test void shouldReturnNullForNullEntity() {
        assertNull(mapper.map(null));
    }
}
