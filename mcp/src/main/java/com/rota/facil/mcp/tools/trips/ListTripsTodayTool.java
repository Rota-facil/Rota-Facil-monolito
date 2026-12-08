package com.rota.facil.mcp.tools.trips;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.journey.business.useCases.trips.ListTripsTodayUseCase;
import com.rota.facil.journey.http.dto.response.trips.TripResponse;
import com.rota.facil.mcp.http.dto.response.trips.McpTripResponse;
import com.rota.facil.mcp.http.mappers.McpTripMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:read')")
@RequiredArgsConstructor
public class ListTripsTodayTool {
    private final ListTripsTodayUseCase listTripsTodayUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpTripMapper mcpTripMapper;

    @McpTool(
            name = "list_trips_today",
            description = "listar de forma paginada as viagens do dia de hoje"
    )
    public Page<McpTripResponse> execute(
            @McpToolParam(description = "número da página solicitada que por padrao é 0 se não for informada", required = false)
            Integer page,

            @McpToolParam(description = "quantidade de elementos da página atual que por padrão é 0 se não for informada", required = false)
            Integer size
    ) {
        page = (page == null) ? 0 : page;
        size = (size == null) ? 10 : size;

        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();
        return this.listTripsTodayUseCase.execute(currentUser, PageRequest.of(page, size))
                .map(this.mcpTripMapper::map)
                ;
    }
}
