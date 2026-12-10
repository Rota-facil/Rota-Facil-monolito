package com.rota.facil.security.http.dto.request.google;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CompleteGoogleLoginRequest(
        @NotNull(message = "Selecione uma prefeitura")
        UUID prefectureId,

        @NotBlank(message = "É obrigatório passar cpf")
        String cpf
) {
}
