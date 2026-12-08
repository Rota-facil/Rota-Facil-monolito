package com.rota.facil.mcp.tools.drivers;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.business.useCases.admin.DeleteDriverUseCase;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:write')")
@RequiredArgsConstructor
public class DeleteDriverTool {
    private final DeleteDriverUseCase deleteDriverUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;

    @McpTool(name = "delete_driver", description = "Desativar um motorista pelo UUID")
    public void execute(@McpToolParam(description = "UUID do motorista") UUID driverId) {
        UserEntity currentUser = fetchAuthenticatedUserPropertiesHelper.execute();
        deleteDriverUseCase.execute(driverId, currentUser);
    }
}
