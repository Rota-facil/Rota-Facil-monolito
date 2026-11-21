package com.rota.facil.prefectures.http.dto.request.prefecture.application;

import com.rota.facil.prefectures.domain.BrazilianState;

public record CreatePrefectureApplicationRequest(
        String name,
        String municipality,
        BrazilianState state,
        String ibgeCode,
        String institutionalEmail,
        String institutionalPhone,
        String responsibleName,
        String responsibleEmail,
        String responsiblePhone,
        String responsibleCpf
) {
}
