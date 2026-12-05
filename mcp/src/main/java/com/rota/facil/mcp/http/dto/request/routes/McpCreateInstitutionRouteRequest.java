package com.rota.facil.mcp.http.dto.request.routes;

import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;
import java.util.UUID;

public record McpCreateInstitutionRouteRequest(
        @NotNull(message = "Instituição é obrigatória")
        UUID institutionId,

        @NotNull(message = "Horário de ida da instituição é obrigatório")
        LocalTime institutionGoing,

        @NotNull(message = "Horário de volta da instituição é obrigatório")
        LocalTime institutionFinish
) {
}
