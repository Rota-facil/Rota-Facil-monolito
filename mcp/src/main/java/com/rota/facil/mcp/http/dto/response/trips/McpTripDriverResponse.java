package com.rota.facil.mcp.http.dto.response.trips;

import com.rota.facil.journey.domain.Delay;
import com.rota.facil.journey.domain.Progress;

import java.time.LocalDateTime;
import java.util.UUID;

public record McpTripDriverResponse(
        UUID id,
        Progress progress,
        Delay delay,
        String description,
        LocalDateTime createdAt
) {
}
