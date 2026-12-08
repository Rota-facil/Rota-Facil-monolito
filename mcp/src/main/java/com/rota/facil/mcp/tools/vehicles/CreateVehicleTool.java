package com.rota.facil.mcp.tools.vehicles;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.files.business.useCases.vehicles.UploadVehiclePhotoUseCase;
import com.rota.facil.mcp.http.dto.request.vehicles.McpVehicleRequest;
import com.rota.facil.mcp.http.dto.response.vehicles.McpVehicleResponse;
import com.rota.facil.mcp.http.mappers.McpVehicleMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.useCases.vehicles.CreateVehicleUseCase;
import com.rota.facil.vehicles.http.dto.request.vehicles.CreateVehicleRequest;
import com.rota.facil.vehicles.http.dto.response.vehicles.CreateVehicleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:write')")
@RequiredArgsConstructor
public class CreateVehicleTool {
    private final CreateVehicleUseCase createVehicleUseCase;
    private final UploadVehiclePhotoUseCase uploadVehiclePhotoUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpVehicleMapper mcpVehicleMapper;

    @McpTool(
            name = "create_vehicle",
            description = "Criar veículos"
    )
    public McpVehicleResponse execute(
            @McpToolParam(
                    description = "uuid do motorista que se não informado, pode vir null",
                    required = false
            )
            UUID driverId,

            @McpToolParam(
                    description = "capacidade, placa e o tipo do veiculo, podendo ser (BUS, CAR e VAN) que para o usuario voce pode interpretar como onibus, carro e van"
            )
            McpVehicleRequest mcpRequest,

            @McpToolParam(
                    description = "id (uuid) da foto do veículo",
                    required = false
            )
            UUID vehiclePhotoId
    ) {
        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();

        CreateVehicleRequest request = this.mcpVehicleMapper.map(mcpRequest, driverId);

        CreateVehicleResponse response = this.createVehicleUseCase.execute(request, currentUser);

        if (vehiclePhotoId != null) {
            this.uploadVehiclePhotoUseCase.execute(vehiclePhotoId, response.id(), currentUser);
        }

        return this.mcpVehicleMapper.map(response);
    }
}
