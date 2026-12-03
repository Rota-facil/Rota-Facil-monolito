package com.rota.facil.mcp.http.dto.response.boardPoints;

import java.util.UUID;

public record McpBoardPointResponse(
        UUID id,
        UUID prefectureId,
        String name,
        Double latitude,
        Double longitude
) {
}
