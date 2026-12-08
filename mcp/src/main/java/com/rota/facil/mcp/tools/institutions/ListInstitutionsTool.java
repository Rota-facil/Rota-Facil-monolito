package com.rota.facil.mcp.tools.institutions;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.mcp.http.dto.response.institutions.McpInstitutionResponse;
import com.rota.facil.mcp.http.mappers.McpInstitutionMapper;
import com.rota.facil.places.business.useCases.institutions.ListInstitutionsUseCase;
import com.rota.facil.places.http.dto.response.institutions.InstitutionResponse;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:read')")
@RequiredArgsConstructor
public class ListInstitutionsTool {
    private final ListInstitutionsUseCase listInstitutionsUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpInstitutionMapper mcpInstitutionMapper;

    @McpTool(name = "list_institutions", description = "lista de forma paginada as instituiçoes da prefeitura")
    public Page<McpInstitutionResponse> execute(
            @McpToolParam(description = "número da página solicitada que por padrao é 0 se não for informada", required = false)
            Integer page,

            @McpToolParam(description = "quantidade de elementos da página atual que por padrão é 0 se não for informada", required = false)
            Integer size
    ) {
        page = (page == null) ? 0 : page;
        size = (size == null) ? 10 : size;

        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();
        return this.listInstitutionsUseCase.execute(PageRequest.of(page, size), currentUser)
                .map(this.mcpInstitutionMapper::map);
    }
}
