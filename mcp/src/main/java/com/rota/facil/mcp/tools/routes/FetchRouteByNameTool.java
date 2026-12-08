package com.rota.facil.mcp.tools.routes;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.journey.business.useCases.routes.FetchRouteByNameUseCase;
import com.rota.facil.mcp.http.dto.response.routes.McpRouteResponse;
import com.rota.facil.mcp.http.mappers.McpRouteMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:read')")
@RequiredArgsConstructor
public class FetchRouteByNameTool {
    private final FetchRouteByNameUseCase fetchRouteByNameUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpRouteMapper mcpRouteMapper;

    @McpTool(name = "get_route_by_name", description = "Carregar uma rota pelo nome")
    public McpRouteResponse execute(@McpToolParam(description = "Nome exato da rota") String name) {
        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();
        return this.mcpRouteMapper.map(this.fetchRouteByNameUseCase.execute(name, currentUser));
    }
}
