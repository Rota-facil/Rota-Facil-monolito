package com.rota.facil.prefectures.http.dto.response.prefecture;

import com.rota.facil.prefectures.domain.enums.Region;
import com.rota.facil.prefectures.domain.enums.BrazilianState;

import java.util.UUID;

public record PrefectureOverviewResponse(
        UUID id,
        String name,
        BrazilianState uf,
        Region region,
        long activeUsers,
        long activeStudents,
        long activeDrivers,
        long activeVehicles,
        long activeRoutes,
        long activeTrips,
        long activeInstitutions,
        long activeBoardPoints
) {}
