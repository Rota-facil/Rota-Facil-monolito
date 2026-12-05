package com.rota.facil.users.http.dto.response.users;

import com.rota.facil.prefectures.domain.enums.Region;
import com.rota.facil.prefectures.domain.enums.BrazilianState;

import java.util.UUID;

public record UserPrefectureResponse(
        UUID id,
        String name,
        BrazilianState uf,
        Region region
) {
}
