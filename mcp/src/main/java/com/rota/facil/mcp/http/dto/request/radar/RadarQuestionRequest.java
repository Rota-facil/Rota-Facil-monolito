package com.rota.facil.mcp.http.dto.request.radar;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RadarQuestionRequest(
        @JsonProperty("previous_response_id")
        String previousResponseId,

        String question
) {
}
