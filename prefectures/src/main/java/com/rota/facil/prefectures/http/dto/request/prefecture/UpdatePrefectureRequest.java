package com.rota.facil.prefectures.http.dto.request.prefecture;

import com.rota.facil.prefectures.domain.enums.Region;
import com.rota.facil.prefectures.domain.enums.BrazilianState;

public record UpdatePrefectureRequest(
        String name,
        BrazilianState uf,
        Region region
) {
}
