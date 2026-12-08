package com.rota.facil.mcp.tools.boardPoints;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.files.business.useCases.boardPoints.UploadBoardPointPhotoUseCase;
import com.rota.facil.mcp.http.dto.request.boardPoints.McpBoardPointRequest;
import com.rota.facil.mcp.http.dto.response.boardPoints.McpBoardPointResponse;
import com.rota.facil.mcp.http.mappers.McpBoardPointMapper;
import com.rota.facil.places.business.useCases.boardpoints.CreateBoardPointUseCase;
import com.rota.facil.places.http.dto.request.boardpoints.CreateBoardPointRequest;
import com.rota.facil.places.http.dto.response.boardpoints.CreateBoardPointResponse;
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
public class CreateBoardPointTool {
    private final CreateBoardPointUseCase createBoardPointUseCase;
    private final UploadBoardPointPhotoUseCase uploadBoardPointPhotoUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpBoardPointMapper mcpBoardPointMapper;

    @McpTool(
            name = "create_board_point",
            description = "criar pontos de embarque"
    )
    public McpBoardPointResponse execute(
            @McpToolParam(
                    description = "Os dados necessários para fazer uma cadastro, sendo a latitude e a longitude se não informadas, devem ser passadas como 0.0"
            )
            McpBoardPointRequest mcpRequest,
            @McpToolParam(description = "id (uuid) da foto do ponto de embarque", required = false)
            UUID boardPointPhotoId
    ) {
        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();

        CreateBoardPointRequest request = this.mcpBoardPointMapper.map(mcpRequest);

        CreateBoardPointResponse response = this.createBoardPointUseCase.execute(request, currentUser);

        if (boardPointPhotoId != null) {
            this.uploadBoardPointPhotoUseCase.execute(boardPointPhotoId, response.id(), currentUser);
        }

        return this.mcpBoardPointMapper.map(response);
    }
}
