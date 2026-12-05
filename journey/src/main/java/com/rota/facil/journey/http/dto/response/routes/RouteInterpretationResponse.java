package com.rota.facil.journey.http.dto.response.routes;

import java.time.LocalDateTime;
import java.util.UUID;

public record RouteInterpretationResponse(
        UUID id,
        UUID routeId,
        String routeInterpretation,
        LocalDateTime createdAt
) {}
