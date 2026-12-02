package com.rota.facil.client.http.dto.request.mcp;

import java.util.List;

public record McpHttpClientRequest(
        String model,
        String input,
        boolean store,
        List<McpHttpClientToolsRequest> tools
) {
}
