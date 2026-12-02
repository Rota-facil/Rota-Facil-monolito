package com.rota.facil.client.http.dto.response.mcp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import tools.jackson.databind.JsonNode;

import java.util.List;

public record McpAiHttpClientResponse(
        String id,
        String status,
        String model,

        @JsonProperty("created_at")
        Long createdAt,

        @JsonProperty("completed_at")
        Long completedAt,

        @JsonProperty("previous_response_id")
        String previousResponseId,

        List<McpAiHttpOutputResponse> output,

        UsageResponse usage,

        JsonNode error,

        @JsonProperty("incomplete_details")
        JsonNode incompleteDetails

) {

    public String getAnswer() {
        return output.stream()
                .filter(item -> "message".equals(item.type()))
                .filter(item -> "assistant".equals(item.role()))
                .filter(item -> item.content() != null)
                .flatMap(item -> item.content().stream())
                .filter(content -> "output_text".equals(content.type()))
                .map(ContentResponse::text)
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.joining("\n"));
    }
}