package com.rota.facil.mcp.tools.boardPoints;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.places.business.useCases.boardpoints.DeleteBoardPointUseCase;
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
public class DeleteBoardPointTool {
    private final DeleteBoardPointUseCase deleteBoardPointUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;

    @McpTool(
            name = "delete_board_point",
            description = "delete um ponto de embarque utilizando o id (uuid) desse ponto"
    )
    public void execute(
            @McpToolParam(
                    description = "identificador do ponto de embarque"
            )
            UUID boardPointId
    ) {
        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();
        this.deleteBoardPointUseCase.execute(boardPointId, currentUser);
    }
}
