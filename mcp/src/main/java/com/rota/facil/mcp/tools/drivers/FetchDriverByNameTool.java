package com.rota.facil.mcp.tools.drivers;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.mcp.http.dto.response.drivers.McpDriverResponse;
import com.rota.facil.mcp.http.mappers.McpDriverMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.business.useCases.admin.FetchDriverByNameUseCase;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:read')")
@RequiredArgsConstructor
public class FetchDriverByNameTool {
    private final FetchDriverByNameUseCase fetchDriverByNameUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpDriverMapper mcpDriverMapper;

    @McpTool(name = "get_driver_by_name", description = "Carregar um motorista pelo nome")
    public McpDriverResponse execute(@McpToolParam(description = "Nome exato do motorista") String name) {
        UserEntity currentUser = fetchAuthenticatedUserPropertiesHelper.execute();
        return mcpDriverMapper.map(fetchDriverByNameUseCase.execute(name, currentUser));
    }
}
