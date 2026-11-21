package com.rota.facil.prefectures.http.dto.response.prefecture.application;

import com.rota.facil.prefectures.domain.enums.BrazilianState;
import com.rota.facil.prefectures.domain.enums.PrefectureValidationStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record PrefectureApplicationResponse(
        UUID id,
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
        String responsibleCpf,
        PrefectureValidationStatus status,
        String rejectionReason,
        String reviewedId,
        LocalDateTime reviewedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
