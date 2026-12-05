package com.rota.facil.journey.persistence.repositories;

import com.rota.facil.journey.persistence.entities.RouteInterpretationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RouteInterpretationRepository extends JpaRepository<RouteInterpretationEntity, UUID> {
    List<RouteInterpretationEntity> findAllByRouteIdAndRoutePrefectureIdOrderByCreatedAtDesc(
            UUID routeId,
            UUID prefectureId
    );
}
