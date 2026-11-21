package com.rota.facil.prefectures.business.useCases.prefectures;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.PrefectureApplicationResponse;
import com.rota.facil.prefectures.http.exceptions.PrefectureApplicationNotFoundException;
import com.rota.facil.prefectures.persistence.entitites.PrefectureApplicationEntity;
import com.rota.facil.prefectures.persistence.mappers.PrefectureApplicationMapper;
import com.rota.facil.prefectures.persistence.repositories.PrefectureApplicationRepository;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class FetchPrefectureApplicationByPublicAccessTokenUseCase {
    private final PrefectureApplicationRepository prefectureApplicationRepository;
    private final PrefectureApplicationMapper prefectureApplicationMapper;

    public PrefectureApplicationResponse execute(UUID publicAccessToken) {
        PrefectureApplicationEntity prefectureApplicationFound = this.prefectureApplicationRepository.findByPublicAccessToken(publicAccessToken)
                .orElseThrow(PrefectureApplicationNotFoundException::new);

        return this.prefectureApplicationMapper.map(prefectureApplicationFound);
    }
}
