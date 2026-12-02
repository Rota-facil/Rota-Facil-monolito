package com.rota.facil.client.http.dto.response.mcp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import tools.jackson.databind.JsonNode;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record McpAiHttpOutputResponse(
        String id,
        String type,
        String status,
        String role,
        String name,
        String arguments,
        String output,

        @JsonProperty("server_label")
        String serverLabel,

        @JsonProperty("approval_request_id")
        String approvalRequestId,

        List<ContentResponse> content,
        List<ToolResponse> tools,
        JsonNode error

) {}