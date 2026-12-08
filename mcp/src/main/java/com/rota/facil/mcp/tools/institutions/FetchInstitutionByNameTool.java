package com.rota.facil.mcp.tools.institutions;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.mcp.http.dto.response.institutions.McpInstitutionResponse;
import com.rota.facil.mcp.http.mappers.McpInstitutionMapper;
import com.rota.facil.places.business.useCases.institutions.FetchInstitutionByNameUseCase;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:read')")
@RequiredArgsConstructor
public class FetchInstitutionByNameTool {
    private final FetchInstitutionByNameUseCase fetchInstitutionByNameUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpInstitutionMapper mcpInstitutionMapper;

    @McpTool(name = "get_institution_by_name", description = "Carregar uma instituição pelo nome")
    public McpInstitutionResponse execute(@McpToolParam(description = "Nome exato da instituição") String name) {
        UserEntity currentUser = fetchAuthenticatedUserPropertiesHelper.execute();
        return mcpInstitutionMapper.map(fetchInstitutionByNameUseCase.execute(name, currentUser));
    }
}
