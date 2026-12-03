package com.rota.facil.mcp.http.dto.response.drivers;

import com.rota.facil.mcp.http.dto.response.users.McpUserPrefectureResponse;
import com.rota.facil.users.domain.Role;

import java.time.LocalDateTime;
import java.util.UUID;

public record McpDriverResponse(
        UUID id,
        McpUserPrefectureResponse prefecture,
        String name,
        String email,
        String cpf,
        String status,
        boolean active,
        Long trips,
        Long completedTrips,
        Double score,
        Role role,
        LocalDateTime createdAt
) {
}
