package com.rota.facil.mcp.tools.routes;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.journey.business.useCases.routes.ListRoutesUseCase;
import com.rota.facil.mcp.http.dto.response.routes.McpRouteResponse;
import com.rota.facil.mcp.http.mappers.McpRouteMapper;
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
public class ListRoutesTool {
    private final ListRoutesUseCase listRoutesUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpRouteMapper mcpRouteMapper;

    @McpTool(name = "list_routes", description = "Listar as rotas ativas da prefeitura de forma paginada")
    public Page<McpRouteResponse> execute(
            @McpToolParam(description = "Número da página, começando em 0", required = false) Integer page,
            @McpToolParam(description = "Quantidade de rotas por página, padrão 10", required = false) Integer size
    ) {
        page = page != null ? page : 0;
        size = size != null ? size : 10;

        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();
        return this.listRoutesUseCase.execute(currentUser, PageRequest.of(page, size))
                .map(this.mcpRouteMapper::map);
    }
}
