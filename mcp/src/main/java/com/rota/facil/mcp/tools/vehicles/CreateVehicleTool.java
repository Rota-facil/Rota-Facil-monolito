package com.rota.facil.mcp.tools.vehicles;

import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.useCases.vehicles.CreateVehicleUseCase;
import com.rota.facil.vehicles.http.dto.request.vehicles.CreateVehicleRequest;
import com.rota.facil.vehicles.http.dto.response.vehicles.CreateVehicleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CreateVehicleTool {
    private final CreateVehicleUseCase createVehicleUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;

    @McpTool(
            name = "create_vehicle",
            description = "Criar veículos"
    )
    public CreateVehicleResponse execute(
            @McpToolParam(
                    description = "espera o identificador do motorista (uuid) que é opcional, capacidade, placa e o tipo do veiculo, podendo ser (BUS, CAR e VAN) que para o usuario voce pode interpretar como onibus, carro e van"
            )
            CreateVehicleRequest request
    ) {
        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();
        return this.createVehicleUseCase.execute(request, currentUser);
    }
}
