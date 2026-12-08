package com.rota.facil.mcp.tools.routes;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.journey.business.useCases.routes.DeactivateRouteUseCase;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:write')")
@RequiredArgsConstructor
public class DeleteRouteTool {
    private final DeactivateRouteUseCase deactivateRouteUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;

    @McpTool(name = "delete_route", description = "Desativar uma rota pelo UUID")
    public void execute(@McpToolParam(description = "UUID da rota") UUID routeId) {
        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();
        this.deactivateRouteUseCase.execute(currentUser, routeId);
    }
}
