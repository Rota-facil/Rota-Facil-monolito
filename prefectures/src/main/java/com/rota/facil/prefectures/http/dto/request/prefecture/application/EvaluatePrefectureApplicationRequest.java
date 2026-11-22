package com.rota.facil.prefectures.http.dto.request.prefecture.application;

import com.rota.facil.prefectures.domain.enums.PrefectureValidationStatus;

public record EvaluatePrefectureApplicationRequest(
        PrefectureValidationStatus status,
        String reasonOfRejection
) {
}
