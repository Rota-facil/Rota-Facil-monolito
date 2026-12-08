package com.rota.facil.mcp.tools.vehicles;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.files.business.useCases.vehicles.UpdateVehiclePhotoUseCase;
import com.rota.facil.mcp.http.dto.request.updates.McpVehicleUpdateRequest;
import com.rota.facil.mcp.http.dto.response.vehicles.McpVehicleResponse;
import com.rota.facil.mcp.http.mappers.McpVehicleMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.useCases.vehicles.UpdateVehicleUseCase;
import com.rota.facil.vehicles.http.dto.response.vehicles.UpdateVehicleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:write')")
@RequiredArgsConstructor
public class UpdateVehicleTool {
    private final UpdateVehicleUseCase updateVehicleUseCase;
    private final UpdateVehiclePhotoUseCase updateVehiclePhotoUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpVehicleMapper mcpVehicleMapper;

    @McpTool(name = "update_vehicle", description = "Atualizar os dados de um veículo")
    public McpVehicleResponse execute(
            @McpToolParam(description = "UUID do veículo") UUID vehicleId,
            @McpToolParam(description = "Dados que devem ser atualizados") McpVehicleUpdateRequest request,
            @McpToolParam(description = "Id da nova foto do veículo", required = false) UUID vehicleNewPhotoId
    ) {
        UserEntity currentUser = fetchAuthenticatedUserPropertiesHelper.execute();

        UpdateVehicleResponse response = updateVehicleUseCase.execute(vehicleId, mcpVehicleMapper.map(request), currentUser);

        if (vehicleNewPhotoId != null) {
            this.updateVehiclePhotoUseCase.execute(vehicleId, vehicleNewPhotoId, currentUser);
        }
        return mcpVehicleMapper.map(response);
    }
}
