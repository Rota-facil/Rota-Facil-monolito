package com.rota.facil.mcp.tools.vehicles;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.mcp.http.dto.response.vehicles.McpVehicleResponse;
import com.rota.facil.mcp.http.mappers.McpVehicleMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.useCases.vehicles.ListVehiclesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:read')")
@RequiredArgsConstructor
public class ListVehiclesTool {
    private final ListVehiclesUseCase listVehiclesUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpVehicleMapper mcpVehicleMapper;

    @McpTool(name = "list_vehicles", description = "Listar os veículos ativos da prefeitura")
    public List<McpVehicleResponse> execute() {
        UserEntity currentUser = fetchAuthenticatedUserPropertiesHelper.execute();
        return listVehiclesUseCase.execute(currentUser).stream().map(mcpVehicleMapper::map).toList();
    }
}
