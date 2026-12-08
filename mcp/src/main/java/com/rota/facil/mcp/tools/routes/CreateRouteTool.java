package com.rota.facil.mcp.tools.routes;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.journey.business.useCases.routes.CreateRouteUseCase;
import com.rota.facil.journey.http.dto.request.routes.CreateRouteRequest;
import com.rota.facil.journey.http.dto.response.routes.RouteResponse;
import com.rota.facil.mcp.http.dto.request.routes.McpCreateRouteRequest;
import com.rota.facil.mcp.http.dto.response.routes.McpRouteResponse;
import com.rota.facil.mcp.http.mappers.McpRouteMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:write')")
@RequiredArgsConstructor
public class CreateRouteTool {
    private final CreateRouteUseCase createRouteUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpRouteMapper mcpRouteMapper;

    @McpTool(name = "create_route", description = "Criar uma rota com veículos, instituições, pontos e horários")
    public McpRouteResponse execute(
            @McpToolParam(description = "Dados da rota, incluindo turno, horários, dias da semana, veículos, instituições e pontos de embarque")
            McpCreateRouteRequest mcpRequest
    ) {
        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();
        CreateRouteRequest request = this.mcpRouteMapper.map(mcpRequest);
        RouteResponse response = this.createRouteUseCase.execute(currentUser, request);
        return this.mcpRouteMapper.map(response);
    }
}
