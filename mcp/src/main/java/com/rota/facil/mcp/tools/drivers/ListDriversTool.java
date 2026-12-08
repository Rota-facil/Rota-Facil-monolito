package com.rota.facil.mcp.tools.drivers;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.mcp.http.dto.response.drivers.McpDriverResponse;
import com.rota.facil.mcp.http.mappers.McpDriverMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.business.useCases.admin.ListDriversUseCase;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:read')")
@RequiredArgsConstructor
public class ListDriversTool {
    private final ListDriversUseCase listDriversUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpDriverMapper mcpDriverMapper;

    @McpTool(name = "list_drivers", description = "Listar os motoristas ativos da prefeitura")
    public List<McpDriverResponse> execute() {
        UserEntity currentUser = fetchAuthenticatedUserPropertiesHelper.execute();
        return listDriversUseCase.execute(currentUser).stream().map(mcpDriverMapper::map).toList();
    }
}
