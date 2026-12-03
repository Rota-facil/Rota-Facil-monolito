package com.rota.facil.mcp.http.mappers;

import com.rota.facil.journey.http.dto.request.trips.CreateTripRequest;
import com.rota.facil.journey.http.dto.response.trips.TripResponse;
import com.rota.facil.mcp.http.dto.request.trips.McpCreateTripRequest;
import com.rota.facil.mcp.http.dto.response.trips.McpTripResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface McpTripMapper  {
    CreateTripRequest map(McpCreateTripRequest mcpRequest);
    McpTripResponse map(TripResponse response);
}
