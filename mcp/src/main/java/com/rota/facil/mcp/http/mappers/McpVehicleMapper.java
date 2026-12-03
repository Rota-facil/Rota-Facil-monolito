package com.rota.facil.mcp.http.mappers;

import com.rota.facil.mcp.http.dto.request.vehicles.McpVehicleRequest;
import com.rota.facil.mcp.http.dto.response.vehicles.McpVehicleResponse;
import com.rota.facil.vehicles.http.dto.request.vehicles.CreateVehicleRequest;
import com.rota.facil.vehicles.http.dto.request.vehicles.UpdateVehicleRequest;
import com.rota.facil.vehicles.http.dto.response.vehicles.CreateVehicleResponse;
import com.rota.facil.vehicles.http.dto.response.vehicles.FetchVehicleResponse;
import com.rota.facil.vehicles.http.dto.response.vehicles.ListVehicleResponse;
import com.rota.facil.vehicles.http.dto.response.vehicles.UpdateVehicleResponse;
import com.rota.facil.vehicles.http.dto.response.vehicles.VehicleResponse;
import org.mapstruct.Mapper;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface McpVehicleMapper {
    CreateVehicleRequest map(McpVehicleRequest request, UUID driverId);
    UpdateVehicleRequest map(com.rota.facil.mcp.http.dto.request.updates.McpVehicleUpdateRequest request);
    McpVehicleResponse map(CreateVehicleResponse response);
    McpVehicleResponse map(VehicleResponse response);
    McpVehicleResponse map(FetchVehicleResponse response);
    McpVehicleResponse map(ListVehicleResponse response);
    McpVehicleResponse map(UpdateVehicleResponse response);
}
