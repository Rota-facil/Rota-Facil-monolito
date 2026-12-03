package com.rota.facil.mcp.http.dto.response.users;

import com.rota.facil.prefectures.domain.enums.Region;

import java.util.UUID;

public record McpUserPrefectureResponse(
        UUID id,
        String name,
        Region region
) {
}
