package com.rota.facil.mcp.tools.drivers;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.files.business.useCases.users.admins.UploadCnhForDriverUseCase;
import com.rota.facil.files.business.useCases.users.admins.UploadProfilePicForDriverUseCase;
import com.rota.facil.mcp.http.dto.request.drivers.McpUpdateDriverRequest;
import com.rota.facil.mcp.http.dto.response.drivers.McpDriverResponse;
import com.rota.facil.mcp.http.mappers.McpDriverMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.business.useCases.admin.UpdateDriverUseCase;
import com.rota.facil.users.http.dto.response.users.UserResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:write')")
@RequiredArgsConstructor
public class UpdateDriverTool {
    private final UpdateDriverUseCase updateDriverUseCase;
    private final UploadProfilePicForDriverUseCase uploadProfilePicForDriverUseCase;
    private final UploadCnhForDriverUseCase uploadCnhForDriverUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpDriverMapper mcpDriverMapper;

    @McpTool(name = "update_driver", description = "Atualizar os dados de um motorista e, opcionalmente, sua foto e CNH")
    public McpDriverResponse execute(
            @McpToolParam(description = "UUID do motorista") UUID driverId,
            @McpToolParam(description = "Dados que devem ser atualizados") McpUpdateDriverRequest request,
            @McpToolParam(description = "Id da nova foto de perfil do motorista", required = false) UUID profilePicId,
            @McpToolParam(description = "Id da nova CNH do motorista", required = false) UUID cnhFileId
    ) {
        UserEntity currentUser = fetchAuthenticatedUserPropertiesHelper.execute();
        UserResponse response = updateDriverUseCase.execute(
                driverId,
                mcpDriverMapper.map(request),
                currentUser
        );

        if (profilePicId != null) {
            uploadProfilePicForDriverUseCase.execute(currentUser, response.id(), profilePicId);
        }
        if (cnhFileId != null) {
            uploadCnhForDriverUseCase.execute(currentUser, response.id(), cnhFileId);
        }

        return mcpDriverMapper.map(response);
    }
}
