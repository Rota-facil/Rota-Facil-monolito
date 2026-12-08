package com.rota.facil.mcp.tools.boardPoints;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.files.business.useCases.boardPoints.UpdateBoardPointPhotoUseCase;
import com.rota.facil.mcp.http.dto.request.updates.McpBoardPointUpdateRequest;
import com.rota.facil.mcp.http.dto.response.boardPoints.McpBoardPointResponse;
import com.rota.facil.mcp.http.mappers.McpBoardPointMapper;
import com.rota.facil.places.business.useCases.boardpoints.UpdateBoardPointUseCase;
import com.rota.facil.places.http.dto.response.boardpoints.BoardPointResponse;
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
public class UpdateBoardPointTool {
    private final UpdateBoardPointUseCase updateBoardPointUseCase;
    private final UpdateBoardPointPhotoUseCase updateBoardPointPhotoUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpBoardPointMapper mcpBoardPointMapper;

    @McpTool(name = "update_board_point", description = "Atualizar os dados de um ponto de embarque")
    public McpBoardPointResponse execute(
            @McpToolParam(description = "UUID do ponto de embarque") UUID boardPointId,
            @McpToolParam(description = "Dados que devem ser atualizados") McpBoardPointUpdateRequest request,
            @McpToolParam(description = "Id da nova foto do ponto de embarque", required = false)
            UUID newBoardPointPhotoId
    ) {
        UserEntity currentUser = fetchAuthenticatedUserPropertiesHelper.execute();
        BoardPointResponse response = updateBoardPointUseCase.execute(
                boardPointId,
                mcpBoardPointMapper.map(request),
                currentUser
        );

        if (newBoardPointPhotoId != null) {
            this.updateBoardPointPhotoUseCase.execute(newBoardPointPhotoId, response.id(), currentUser);
        }

        return mcpBoardPointMapper.map(response);
    }
}
