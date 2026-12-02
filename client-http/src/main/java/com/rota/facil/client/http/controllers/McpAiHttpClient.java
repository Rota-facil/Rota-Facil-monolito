package com.rota.facil.client.http.controllers;

import com.rota.facil.client.http.dto.response.mcp.McpAiHttpClientResponse;
import com.rota.facil.client.http.dto.request.mcp.McpHttpClientRequest;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.PostExchange;

public interface McpAiHttpClient {
    @PostExchange("/responses")
    McpAiHttpClientResponse ask(@RequestBody McpHttpClientRequest request);
}
