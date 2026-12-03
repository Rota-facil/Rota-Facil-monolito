package com.rota.facil.mcp.http.mappers;

import com.rota.facil.mcp.http.dto.request.boardPoints.McpBoardPointRequest;
import com.rota.facil.mcp.http.dto.response.boardPoints.McpBoardPointResponse;
import com.rota.facil.places.http.dto.request.boardpoints.CreateBoardPointRequest;
import com.rota.facil.places.http.dto.request.boardpoints.UpdateBoardPointRequest;
import com.rota.facil.places.http.dto.response.boardpoints.BoardPointResponse;
import com.rota.facil.places.http.dto.response.boardpoints.CreateBoardPointResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface McpBoardPointMapper {
    CreateBoardPointRequest map (McpBoardPointRequest request);
    UpdateBoardPointRequest map(com.rota.facil.mcp.http.dto.request.updates.McpBoardPointUpdateRequest request);
    McpBoardPointResponse map(CreateBoardPointResponse response);
    McpBoardPointResponse map(BoardPointResponse response);
}
