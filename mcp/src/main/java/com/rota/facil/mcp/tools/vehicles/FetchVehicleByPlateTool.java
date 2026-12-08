package com.rota.facil.mcp.tools.vehicles;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.mcp.http.dto.response.vehicles.McpVehicleResponse;
import com.rota.facil.mcp.http.mappers.McpVehicleMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.useCases.vehicles.FetchVehicleByPlateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:read')")
@RequiredArgsConstructor
public class FetchVehicleByPlateTool {
    private final FetchVehicleByPlateUseCase fetchVehicleByPlateUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpVehicleMapper mcpVehicleMapper;

    @McpTool(name = "get_vehicle_by_plate", description = "Carregar um veículo pela placa")
    public McpVehicleResponse execute(@McpToolParam(description = "Placa do veículo") String plate) {
        UserEntity currentUser = fetchAuthenticatedUserPropertiesHelper.execute();
        return mcpVehicleMapper.map(fetchVehicleByPlateUseCase.execute(plate, currentUser));
    }
}
