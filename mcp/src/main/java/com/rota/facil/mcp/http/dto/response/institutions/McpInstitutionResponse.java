package com.rota.facil.mcp.http.dto.response.institutions;

import java.time.LocalDateTime;
import java.util.UUID;

public record McpInstitutionResponse(
        UUID id,
        UUID prefectureId,
        String name,
        Double latitude,
        Double longitude,
        LocalDateTime createdAt
) {
}
