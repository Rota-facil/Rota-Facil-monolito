package com.rota.facil.prefectures.business.useCases.prefectures;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.prefectures.http.dto.request.prefecture.application.CreatePrefectureApplicationRequest;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.CreatePrefectureApplicationResponse;
import com.rota.facil.prefectures.persistence.entitites.PrefectureApplicationEntity;
import com.rota.facil.prefectures.persistence.mappers.PrefectureApplicationMapper;
import com.rota.facil.prefectures.persistence.repositories.PrefectureApplicationRepository;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class CreatePrefectureApplicationUseCase {
    private final PrefectureApplicationRepository prefectureApplicationRepository;
    private final PrefectureApplicationMapper prefectureApplicationMapper;

    public CreatePrefectureApplicationResponse execute(CreatePrefectureApplicationRequest request) {
        PrefectureApplicationEntity preSaved = this.prefectureApplicationMapper.map(request);
        return this.prefectureApplicationMapper.mapCreate(
                this.prefectureApplicationRepository.save(preSaved)
        );
    }
}
