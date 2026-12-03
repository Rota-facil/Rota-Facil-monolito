package com.rota.facil.client.http.dto.request.mcp;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record McpHttpClientRequest(
        String model,
        String input,
        boolean store,
        List<McpHttpClientToolsRequest> tools,

        @JsonProperty(value = "previous_response_id")
        String previousResponseId
) {
}
