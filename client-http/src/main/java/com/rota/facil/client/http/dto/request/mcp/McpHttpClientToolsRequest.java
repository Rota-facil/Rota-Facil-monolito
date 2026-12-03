package com.rota.facil.client.http.dto.request.mcp;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record McpHttpClientToolsRequest (
        String type,

        @JsonProperty(value = "server_label")
        String serverLabel,

        @JsonProperty(value = "tunnel_id")
        String tunnelId,

        String authorization,

        @JsonProperty(value = "require_approval")
        String requireApproval
) {
}
