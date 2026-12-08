package com.rota.facil.mcp.tools.vehicles;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.useCases.vehicles.DeleteVehicleUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:write')")
@RequiredArgsConstructor
public class DeleteVehicleTool {
    private final DeleteVehicleUseCase deleteVehicleUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;

    @McpTool(name = "delete_vehicle", description = "Excluir um veículo pelo UUID")
    public void execute(@McpToolParam(description = "UUID do veículo") UUID vehicleId) {
        UserEntity currentUser = fetchAuthenticatedUserPropertiesHelper.execute();
        deleteVehicleUseCase.execute(vehicleId, currentUser);
    }
}
