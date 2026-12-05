package com.rota.facil.prefectures.business.useCases.prefectures;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.prefectures.business.helpers.FetchPrefectureByIdHelper;
import com.rota.facil.prefectures.domain.intermodule.ports.overview.FetchPrefectureOverviewPort;
import com.rota.facil.prefectures.http.dto.response.prefecture.PrefectureOverviewResponse;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class FetchPrefectureOverviewUseCase {
    private final FetchPrefectureByIdHelper fetchPrefectureByIdHelper;
    private final FetchPrefectureOverviewPort fetchPrefectureOverviewPort;

    public PrefectureOverviewResponse execute(UUID prefectureId) {
        PrefectureEntity prefecture = fetchPrefectureByIdHelper.execute(prefectureId);
        FetchPrefectureOverviewPort.PrefectureOverviewData overview =
                fetchPrefectureOverviewPort.execute(prefectureId);

        return new PrefectureOverviewResponse(
                prefecture.getId(),
                prefecture.getName(),
                prefecture.getUf(),
                prefecture.getRegion(),
                overview.activeUsers(),
                overview.activeStudents(),
                overview.activeDrivers(),
                overview.activeVehicles(),
                overview.activeRoutes(),
                overview.activeTrips(),
                overview.activeInstitutions(),
                overview.activeBoardPoints()
        );
    }
}
