package com.rota.facil.mcp.http.dto.request.drivers;

public record McpUpdateDriverRequest(
        String name,
        String email,
        String cpf
) {
}
