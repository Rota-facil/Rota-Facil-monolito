package com.rota.facil.mcp.http.dto.request.boardPoints;

import java.util.UUID;

public record McpBoardPointRequest(
        UUID id,
        UUID prefectureId,
        String name,
        Double latitude,
        Double longitude
) {
}
