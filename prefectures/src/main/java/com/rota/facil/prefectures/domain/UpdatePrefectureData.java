package com.rota.facil.prefectures.domain;

import com.rota.facil.prefectures.domain.enums.Region;

public record UpdatePrefectureData(
        String name,
        Region region
) {
}
