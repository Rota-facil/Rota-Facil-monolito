package com.rota.facil.mcp.http.mappers;

import com.rota.facil.mcp.http.dto.request.drivers.McpCreateDriverRequest;
import com.rota.facil.mcp.http.dto.request.drivers.McpUpdateDriverRequest;
import com.rota.facil.mcp.http.dto.response.drivers.McpDriverResponse;
import com.rota.facil.users.http.dto.request.users.CreateDriverRequest;
import com.rota.facil.users.http.dto.request.users.UpdateAccountRequest;
import com.rota.facil.users.http.dto.response.users.UserResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface McpDriverMapper {
    CreateDriverRequest map(McpCreateDriverRequest request);
    UpdateAccountRequest map(McpUpdateDriverRequest request);
    McpDriverResponse map(UserResponse response);
}
