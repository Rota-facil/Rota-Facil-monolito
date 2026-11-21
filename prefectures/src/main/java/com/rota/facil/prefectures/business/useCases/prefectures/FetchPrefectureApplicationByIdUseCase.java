package com.rota.facil.prefectures.business.useCases.prefectures;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.prefectures.business.helpers.FetchPrefectureApplicationByIdHelper;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.PrefectureApplicationResponse;
import com.rota.facil.prefectures.persistence.mappers.PrefectureApplicationMapper;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class FetchPrefectureApplicationByIdUseCase {
    private final FetchPrefectureApplicationByIdHelper fetchPrefectureApplicationByIdHelper;
    private final PrefectureApplicationMapper prefectureApplicationMapper;

    public PrefectureApplicationResponse execute(UUID applicationId) {
        return this.prefectureApplicationMapper.map(
                this.fetchPrefectureApplicationByIdHelper.execute(applicationId)
        );
    }
}
