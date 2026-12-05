package com.rota.facil.mcp.http.dto.response.users;

import com.rota.facil.prefectures.domain.enums.Region;
import com.rota.facil.prefectures.domain.enums.BrazilianState;

import java.util.UUID;

public record McpUserPrefectureResponse(
        UUID id,
        String name,
        BrazilianState uf,
        Region region
) {
}
