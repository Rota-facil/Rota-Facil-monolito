package com.rota.facil.client.http.dto.response.mcp;

import com.fasterxml.jackson.annotation.JsonProperty;

public record UsageResponse(
        @JsonProperty("input_tokens")
        Long inputTokens,

        @JsonProperty("output_tokens")
        Long outputTokens,

        @JsonProperty("total_tokens")
        Long totalTokens,

        @JsonProperty("input_tokens_details")
        InputTokensDetailsResponse inputTokensDetails,

        @JsonProperty("output_tokens_details")
        OutputTokensDetailsResponse outputTokensDetails

) {}