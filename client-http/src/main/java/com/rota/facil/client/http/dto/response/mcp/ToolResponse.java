package com.rota.facil.client.http.dto.response.mcp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import tools.jackson.databind.JsonNode;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ToolResponse(
        String name,
        String description,

        @JsonProperty("input_schema")
        JsonNode inputSchema,

        JsonNode annotations

) {}