package com.rota.facil.client.http.dto.response.mcp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ContentResponse(
        String type,
        String text
) {}