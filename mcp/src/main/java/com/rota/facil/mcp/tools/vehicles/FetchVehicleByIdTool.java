package com.rota.facil.mcp.tools.vehicles;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.mcp.http.dto.response.vehicles.McpVehicleResponse;
import com.rota.facil.mcp.http.mappers.McpVehicleMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.useCases.vehicles.FetchVehicleUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:read')")
@RequiredArgsConstructor
public class FetchVehicleByIdTool {
    private final FetchVehicleUseCase fetchVehicleUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpVehicleMapper mcpVehicleMapper;

    @McpTool(name = "get_vehicle_by_id", description = "Carregar um veículo pelo identificador UUID")
    public McpVehicleResponse execute(@McpToolParam(description = "UUID do veículo") UUID vehicleId) {
        UserEntity currentUser = fetchAuthenticatedUserPropertiesHelper.execute();
        return mcpVehicleMapper.map(fetchVehicleUseCase.execute(vehicleId, currentUser));
    }
}
