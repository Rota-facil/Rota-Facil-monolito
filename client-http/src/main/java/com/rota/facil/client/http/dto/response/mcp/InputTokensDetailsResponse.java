package com.rota.facil.client.http.dto.response.mcp;

import com.fasterxml.jackson.annotation.JsonProperty;

public record InputTokensDetailsResponse(
        @JsonProperty("cached_tokens")
        Long cachedTokens

){}