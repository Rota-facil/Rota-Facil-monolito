package com.rota.facil.prefectures.domain;

import com.rota.facil.prefectures.domain.enums.Region;
import com.rota.facil.prefectures.domain.enums.BrazilianState;

public record UpdatePrefectureData(
        String name,
        BrazilianState uf,
        Region region
) {
}
