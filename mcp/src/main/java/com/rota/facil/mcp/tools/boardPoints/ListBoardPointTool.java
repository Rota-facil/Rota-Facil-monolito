package com.rota.facil.mcp.tools.boardPoints;
import org.springframework.security.access.prepost.PreAuthorize;

import com.rota.facil.mcp.http.dto.response.boardPoints.McpBoardPointResponse;
import com.rota.facil.mcp.http.mappers.McpBoardPointMapper;
import com.rota.facil.places.business.useCases.boardpoints.ListBoardPointsUseCase;
import com.rota.facil.places.http.dto.response.boardpoints.BoardPointResponse;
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
public class ListBoardPointTool {
    private final ListBoardPointsUseCase listBoardPointsUseCase;
    private final FetchAuthenticatedUserPropertiesHelper fetchAuthenticatedUserPropertiesHelper;
    private final McpBoardPointMapper mcpBoardPointMapper;


    @McpTool(
            name = "list_board_points",
            description = "listar os pontos de embarque de forma paginada"
    )
    public Page<McpBoardPointResponse> execute(
            @McpToolParam(description = "numero da pagina onde os dados vao ser visualizados. Se não for passado nenhum, entao deve ser setado para 0")
            Integer page,

            @McpToolParam(description = "quantidade de elementos que vão aparecer na pagina. Se não for passado nenhum, então deve ser settado para 10")
            Integer size
    ) {
        page = (page != null) ? page : 0;
        size = (size != null) ? size : 10;

        UserEntity currentUser = this.fetchAuthenticatedUserPropertiesHelper.execute();
        return this.listBoardPointsUseCase.execute(PageRequest.of(page, size), currentUser)
                .map(this.mcpBoardPointMapper::map);
    }
}
