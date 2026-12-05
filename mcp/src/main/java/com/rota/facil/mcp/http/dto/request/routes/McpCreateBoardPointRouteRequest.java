package com.rota.facil.mcp.http.dto.request.routes;

import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;
import java.util.UUID;

public record McpCreateBoardPointRouteRequest(
        @NotNull(message = "Ponto de embarque é obrigatório")
        UUID boardPointId,

        @NotNull(message = "Horário de ida do ponto de embarque é obrigatório")
        LocalTime boardTimeGoing,

        @NotNull(message = "Horário de volta do ponto de embarque é obrigatório")
        LocalTime boardTimeFinish
) {
}
