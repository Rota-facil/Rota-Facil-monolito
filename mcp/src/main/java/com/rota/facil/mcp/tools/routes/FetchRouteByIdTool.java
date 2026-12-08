package com.rota.facil.mcp.tools.routes;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.journey.business.useCases.routes.FetchRouteByIdUseCase;
import com.rota.facil.mcp.http.dto.response.routes.McpRouteResponse;
import com.rota.facil.mcp.http.mappers.McpRouteMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:read')")
@RequiredArgsConstructor
public class FetchRouteByIdTool {
    private final FetchRouteByIdUseCase fetchRouteByIdUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpRouteMapper mcpRouteMapper;

    @McpTool(name = "get_route_by_id", description = "Carregar uma rota pelo UUID")
    public McpRouteResponse execute(@McpToolParam(description = "UUID da rota") UUID routeId) {
        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();
        return this.mcpRouteMapper.map(this.fetchRouteByIdUseCase.execute(currentUser, routeId));
    }
}
