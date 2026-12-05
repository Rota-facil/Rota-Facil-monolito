package com.rota.facil.mcp.http.dto.request.routes;

import com.rota.facil.journey.domain.DaysOfWeek;
import com.rota.facil.journey.domain.Shift;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record McpCreateRouteRequest(
        @NotNull(message = "Turno é obrigatório")
        Shift shift,

        @NotNull(message = "Nome da rota é obrigatório")
        String name,

        @NotNull(message = "Horário de ida é obrigatório")
        LocalTime going,

        @NotNull(message = "Horário de volta é obrigatório")
        LocalTime return_,

        @NotNull(message = "Horário de finalização de ida é obrigatório")
        LocalTime goingFinish,

        @NotNull(message = "Horário de finalização de volta é obrigatório")
        LocalTime returnFinish,

        @NotNull(message = "Dias da semana são obrigatórios")
        List<DaysOfWeek> daysOfWeek,

        @NotNull(message = "Veículos são obrigatórios")
        List<UUID> vehicles,

        @NotNull(message = "Instituições são obrigatórias")
        List<McpCreateInstitutionRouteRequest> institutions,

        @NotNull(message = "Pontos de embarque são obrigatórios")
        List<McpCreateBoardPointRouteRequest> boardPoints
) {
}
