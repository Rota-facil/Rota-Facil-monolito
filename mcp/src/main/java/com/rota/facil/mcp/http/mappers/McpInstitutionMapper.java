package com.rota.facil.mcp.http.mappers;

import com.rota.facil.mcp.http.dto.request.institutions.McpInstitutionRequest;
import com.rota.facil.mcp.http.dto.response.institutions.McpInstitutionResponse;
import com.rota.facil.places.http.dto.request.institutions.CreateInstitutionRequest;
import com.rota.facil.places.http.dto.request.institutions.UpdateInstitutionRequest;
import com.rota.facil.places.http.dto.response.institutions.CreateInstitutionResponse;
import com.rota.facil.places.http.dto.response.institutions.InstitutionResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface McpInstitutionMapper {
    CreateInstitutionRequest map(McpInstitutionRequest request);
    UpdateInstitutionRequest map(com.rota.facil.mcp.http.dto.request.updates.McpInstitutionUpdateRequest request);
    McpInstitutionResponse map(InstitutionResponse response);
    McpInstitutionResponse map(CreateInstitutionResponse response);
}
