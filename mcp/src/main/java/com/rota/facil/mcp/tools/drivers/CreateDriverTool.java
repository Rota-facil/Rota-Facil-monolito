package com.rota.facil.mcp.tools.drivers;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.files.business.useCases.users.admins.UploadCnhForDriverUseCase;
import com.rota.facil.files.business.useCases.users.admins.UploadProfilePicForDriverUseCase;
import com.rota.facil.mcp.http.dto.request.drivers.McpCreateDriverRequest;
import com.rota.facil.mcp.http.dto.response.drivers.McpDriverResponse;
import com.rota.facil.mcp.http.mappers.McpDriverMapper;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.business.useCases.admin.CreateDriverUseCase;
import com.rota.facil.users.http.dto.request.users.CreateDriverRequest;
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
public class CreateDriverTool {
    private final CreateDriverUseCase createDriverUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final UploadProfilePicForDriverUseCase uploadProfilePicForDriverUseCase;
    private final UploadCnhForDriverUseCase uploadCnhForDriverUseCase;
    private final McpDriverMapper mcpDriverMapper;

    @McpTool(
            name = "create_driver",
            description = "Funcionalidade para criar um motorista"
    )
    public McpDriverResponse execute(
            @McpToolParam(
                description = "Cadastro de nome, email e cpf"
            )
            McpCreateDriverRequest mcpRequest,

            @McpToolParam(description = "Id da foto de perfil do motorista", required = false)
            UUID profilePicId,

            @McpToolParam(description = "Id da cnh do motorista", required = false)
            UUID cnhFileId
    ) {
        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();

        CreateDriverRequest request = this.mcpDriverMapper.map(mcpRequest);

        UserResponse response = this.createDriverUseCase.execute(currentUser, request);

        if (profilePicId != null) this.uploadProfilePicForDriverUseCase.execute(currentUser, response.id(), profilePicId);
        if (cnhFileId != null) this.uploadCnhForDriverUseCase.execute(currentUser, response.id(), cnhFileId);

        return this.mcpDriverMapper.map(response);
    }
}
