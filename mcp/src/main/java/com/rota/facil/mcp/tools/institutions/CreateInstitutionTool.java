package com.rota.facil.mcp.tools.institutions;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.files.business.useCases.institutions.UploadInstitutionPhotoUseCase;
import com.rota.facil.mcp.http.dto.request.institutions.McpInstitutionRequest;
import com.rota.facil.mcp.http.dto.response.institutions.McpInstitutionResponse;
import com.rota.facil.mcp.http.mappers.McpInstitutionMapper;
import com.rota.facil.places.business.useCases.institutions.CreateInstitutionUseCase;
import com.rota.facil.places.http.dto.response.institutions.CreateInstitutionResponse;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:write')")
@RequiredArgsConstructor
public class CreateInstitutionTool {
    private final CreateInstitutionUseCase createInstitutionUseCase;
    private final UploadInstitutionPhotoUseCase uploadInstitutionPhotoUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpInstitutionMapper mcpInstitutionMapper;

    @McpTool(name = "create_institution", description = "cria uma instituição ao criar, retorna ela já cadastrada")
    public McpInstitutionResponse execute(
            @McpToolParam(description = "Dados para cadastrar uma instituição: nome, latitude e longitude (se latitude e longitude nao forem informados, pode passar como 0.0)")
            McpInstitutionRequest mcpRequest,

            @McpToolParam(description = "id (uuid) da foto da instituicao", required = false)
            UUID institutionPhotoId
    ) {
        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();

        CreateInstitutionResponse response = this.createInstitutionUseCase.execute(this.mcpInstitutionMapper.map(mcpRequest), currentUser);

        if (institutionPhotoId != null) {
            this.uploadInstitutionPhotoUseCase.execute(institutionPhotoId, response.id(), currentUser);
        }

        return this.mcpInstitutionMapper.map(response);
    }
}
