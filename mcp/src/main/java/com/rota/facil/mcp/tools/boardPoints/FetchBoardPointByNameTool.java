package com.rota.facil.mcp.tools.boardPoints;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.mcp.http.dto.response.boardPoints.McpBoardPointResponse;
import com.rota.facil.mcp.http.mappers.McpBoardPointMapper;
import com.rota.facil.places.business.useCases.boardpoints.FetchBoardPointByNameUseCase;
import com.rota.facil.security.business.helpers.FetchAuthenticatedUserPropertiesHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
@PreAuthorize("hasAuthority('SCOPE_mcp:read')")
@RequiredArgsConstructor
public class FetchBoardPointByNameTool {
    private final FetchBoardPointByNameUseCase fetchBoardPointByNameUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpBoardPointMapper mcpBoardPointMapper;

    @McpTool(name = "get_board_point_by_name", description = "Carregar um ponto de embarque pelo nome")
    public McpBoardPointResponse execute(@McpToolParam(description = "Nome exato do ponto de embarque") String name) {
        UserEntity currentUser = fetchAuthenticatedUserPropertiesHelper.execute();
        return mcpBoardPointMapper.map(fetchBoardPointByNameUseCase.execute(name, currentUser));
    }
}
