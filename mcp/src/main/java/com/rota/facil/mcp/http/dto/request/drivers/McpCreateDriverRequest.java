package com.rota.facil.mcp.http.dto.request.drivers;

import jakarta.validation.constraints.NotBlank;

public record McpCreateDriverRequest(
        @NotBlank(message = "Nome é obrigatório")
        String name,

        @NotBlank(message = "Email é obrigatório")
        String email,

        @NotBlank(message = "Cpf é obrigatório")
        String cpf
) {
}
