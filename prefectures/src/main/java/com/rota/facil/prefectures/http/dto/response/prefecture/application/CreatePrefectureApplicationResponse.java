package com.rota.facil.prefectures.http.dto.response.prefecture.application;

import java.util.UUID;

public record CreatePrefectureApplicationResponse(
        UUID id,
        String publicAccessToken
) {
}
