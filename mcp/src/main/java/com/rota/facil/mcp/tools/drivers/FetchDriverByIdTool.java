package com.rota.facil.mcp.tools.drivers;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.mcp.http.dto.response.drivers.McpDriverResponse;
import com.rota.facil.mcp.http.mappers.McpDriverMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.business.useCases.admin.FetchDriverUseCase;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:read')")
@RequiredArgsConstructor
public class FetchDriverByIdTool {
    private final FetchDriverUseCase fetchDriverUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpDriverMapper mcpDriverMapper;

    @McpTool(name = "get_driver_by_id", description = "Carregar um motorista pelo UUID")
    public McpDriverResponse execute(@McpToolParam(description = "UUID do motorista") UUID driverId) {
        UserEntity currentUser = fetchAuthenticatedUserPropertiesHelper.execute();
        return mcpDriverMapper.map(fetchDriverUseCase.execute(driverId, currentUser));
    }
}
