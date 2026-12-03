package com.rota.facil.client.http.dto.request.intelligence;

import java.util.List;

public record RadarAgentRequest(
        String question,
        String previousResponseId,
        List<RadarAgentFileRequest> files,
        String mcpAuthorization
) {
}
