package com.rota.facil.mcp.http.mappers;

import com.rota.facil.journey.http.dto.request.routes.CreateBoardPointRouteRequest;
import com.rota.facil.journey.http.dto.request.routes.CreateInstitutionRouteRequest;
import com.rota.facil.journey.http.dto.request.routes.CreateRouteRequest;
import com.rota.facil.journey.http.dto.response.routes.RouteResponse;
import com.rota.facil.mcp.http.dto.request.routes.McpCreateBoardPointRouteRequest;
import com.rota.facil.mcp.http.dto.request.routes.McpCreateInstitutionRouteRequest;
import com.rota.facil.mcp.http.dto.request.routes.McpCreateRouteRequest;
import com.rota.facil.mcp.http.dto.response.routes.McpRouteResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface McpRouteMapper {
    CreateRouteRequest map(McpCreateRouteRequest request);

    CreateInstitutionRouteRequest map(McpCreateInstitutionRouteRequest request);

    CreateBoardPointRouteRequest map(McpCreateBoardPointRouteRequest request);

    McpRouteResponse map(RouteResponse response);
}
