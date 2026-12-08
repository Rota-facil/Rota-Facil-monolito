package com.rota.facil.mcp.tools.institutions;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.files.business.useCases.institutions.UpdateInstitutionPhotoUseCase;
import com.rota.facil.mcp.http.dto.request.updates.McpInstitutionUpdateRequest;
import com.rota.facil.mcp.http.dto.response.institutions.McpInstitutionResponse;
import com.rota.facil.mcp.http.mappers.McpInstitutionMapper;
import com.rota.facil.places.business.useCases.institutions.UpdateInstitutionUseCase;
import com.rota.facil.places.http.dto.response.institutions.InstitutionResponse;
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
public class UpdateInstitutionTool {
    private final UpdateInstitutionUseCase updateInstitutionUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final UpdateInstitutionPhotoUseCase updateInstitutionPhotoUseCase;
    private final McpInstitutionMapper mcpInstitutionMapper;

    @McpTool(name = "update_institution", description = "Atualizar os dados de uma instituição")
    public McpInstitutionResponse execute(
            @McpToolParam(description = "UUID da instituição") UUID institutionId,
            @McpToolParam(description = "Dados que devem ser atualizados") McpInstitutionUpdateRequest request,
            @McpToolParam(description = "Id da nova foto da instituição", required = false) UUID newInstitutionPhotoId
    ) {
        UserEntity currentUser = fetchAuthenticatedUserPropertiesHelper.execute();

        InstitutionResponse response = updateInstitutionUseCase.execute(institutionId, mcpInstitutionMapper.map(request), currentUser);

        if (newInstitutionPhotoId != null) {
            this.updateInstitutionPhotoUseCase.execute(newInstitutionPhotoId, response.id(), currentUser);
        }

        return mcpInstitutionMapper.map(response);
    }
}
