package com.rota.facil.mcp.tools.institutions;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.places.business.useCases.institutions.DeleteInstitutionUseCase;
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
public class DeleteInstitutionTool {
    private final DeleteInstitutionUseCase deleteInstitutionUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;

    @McpTool(
            name = "delete_institution",
            description = "deletar instituição através de seu Id (uuid)"
    )
    public void execute(
            @McpToolParam(
                    description = "identificador da instituição uuid"
            )
            UUID institutionId
    ) {
        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();
        this.deleteInstitutionUseCase.execute(institutionId, currentUser);
    }
}
