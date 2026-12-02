package com.rota.facil.client.http.dto.response.mcp;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OutputTokensDetailsResponse(
        @JsonProperty("reasoning_tokens")
        Long reasoningTokens
) {}