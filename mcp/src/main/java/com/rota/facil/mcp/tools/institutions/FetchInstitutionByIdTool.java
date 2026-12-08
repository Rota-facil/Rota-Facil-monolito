package com.rota.facil.mcp.tools.institutions;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.mcp.http.dto.response.institutions.McpInstitutionResponse;
import com.rota.facil.mcp.http.mappers.McpInstitutionMapper;
import com.rota.facil.places.business.useCases.institutions.FetchInstitutionUseCase;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:read')")
@RequiredArgsConstructor
public class FetchInstitutionByIdTool {
    private final FetchInstitutionUseCase fetchInstitutionUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpInstitutionMapper mcpInstitutionMapper;

    @McpTool(name = "get_institution_by_id", description = "Carregar uma instituição pelo UUID")
    public McpInstitutionResponse execute(@McpToolParam(description = "UUID da instituição") UUID institutionId) {
        UserEntity currentUser = fetchAuthenticatedUserPropertiesHelper.execute();
        return mcpInstitutionMapper.map(fetchInstitutionUseCase.execute(institutionId, currentUser));
    }
}
