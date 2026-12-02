package com.rota.facil.mcp.tools;

import com.rota.facil.places.business.useCases.institutions.CreateInstitutionUseCase;
import com.rota.facil.places.http.dto.request.institutions.CreateInstitutionRequest;
import com.rota.facil.places.http.dto.response.institutions.CreateInstitutionResponse;
import com.rota.facil.places.http.dto.response.institutions.InstitutionResponse;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CreateInstitutionTool {
    private final CreateInstitutionUseCase createInstitutionUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;

    @McpTool(name = "create_institution", description = "cria uma instituição ao criar, retorna ela já cadastrada")
    public CreateInstitutionResponse execute(
            @McpToolParam(description = "Dados para cadastrar uma instituição: nome, latitude e longitude (se latitude e longitude nao forem informados, pode passar como 0.0)")
            CreateInstitutionRequest request
    ) {
        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();

        return this.createInstitutionUseCase.execute(request, currentUser);
    }
}
