package com.rota.facil.mcp.tools.trips;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.journey.business.useCases.trips.CreateTripUseCase;
import com.rota.facil.journey.http.dto.request.trips.CreateTripRequest;
import com.rota.facil.journey.http.dto.response.trips.TripResponse;
import com.rota.facil.mcp.http.dto.request.trips.McpCreateTripRequest;
import com.rota.facil.mcp.http.dto.response.trips.McpTripResponse;
import com.rota.facil.mcp.http.mappers.McpTripMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:write')")
@RequiredArgsConstructor
public class CreateTripTool {
    private final CreateTripUseCase createTripUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpTripMapper mcpTripMapper;

    @McpTool(
            name = "create_trip",
            description = "Cria uma viagem"
    )
    public McpTripResponse execute(
            @McpToolParam(
                    description = "Cria uma viagem associando o id da rota (uuid) com o id do veiculo (uuid) e passando um nome para a viagem que pode ser ignorado"
            )
            McpCreateTripRequest mcpRequest
    ) {
        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();

        CreateTripRequest request = this.mcpTripMapper.map(mcpRequest);
        TripResponse response = this.createTripUseCase.execute(currentUser, request);

        return this.mcpTripMapper.map(response);
    }
}
