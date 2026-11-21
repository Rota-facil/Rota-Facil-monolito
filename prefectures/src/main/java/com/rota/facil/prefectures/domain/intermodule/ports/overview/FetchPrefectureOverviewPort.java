package com.rota.facil.prefectures.domain.intermodule.ports.overview;

import java.util.UUID;

public interface FetchPrefectureOverviewPort {
    PrefectureOverviewData execute(UUID prefectureId);

    record PrefectureOverviewData(
            long activeUsers,
            long activeStudents,
            long activeDrivers,
            long activeVehicles,
            long activeRoutes,
            long activeTrips,
            long activeInstitutions,
            long activeBoardPoints
    ) {}
}
