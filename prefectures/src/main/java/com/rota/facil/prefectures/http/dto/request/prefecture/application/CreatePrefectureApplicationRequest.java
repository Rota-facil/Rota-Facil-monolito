package com.rota.facil.prefectures.http.dto.request.prefecture.application;

import com.rota.facil.prefectures.domain.enums.BrazilianState;

public record CreatePrefectureApplicationRequest(
        String name,
        String municipality,
        BrazilianState state,
        String ibgeCode,
        String cnpj,
        String institutionalEmail,
        String institutionalPhone,
        String responsibleName,
        String responsibleEmail,
        String responsiblePhone,
        String responsibleCpf
) {
}
