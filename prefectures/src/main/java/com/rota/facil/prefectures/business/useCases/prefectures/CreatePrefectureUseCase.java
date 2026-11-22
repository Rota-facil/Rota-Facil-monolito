package com.rota.facil.prefectures.business.useCases.prefectures;

import com.rota.facil.prefectures.business.helpers.CreatePrefectureHelper;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.prefectures.http.dto.request.prefecture.CreatePrefectureRequest;
import com.rota.facil.prefectures.http.dto.response.prefecture.CreatePrefectureResponse;
import com.rota.facil.prefectures.persistence.mappers.PrefectureMapper;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;

@UseCase
@RequiredArgsConstructor
public class CreatePrefectureUseCase {
    private final CreatePrefectureHelper createPrefectureHelper;
    private final PrefectureMapper prefectureMapper;

    @Transactional
    public CreatePrefectureResponse execute(CreatePrefectureRequest request) {
        PrefectureEntity saved = this.createPrefectureHelper.execute(request);
        return prefectureMapper.map(saved);
    }
}
