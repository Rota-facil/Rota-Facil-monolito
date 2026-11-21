package com.rota.facil.prefectures.business.useCases.prefectures;

import com.rota.facil.prefectures.http.dto.response.prefecture.PrefectureResponse;
import com.rota.facil.prefectures.persistence.mappers.PrefectureMapper;
import com.rota.facil.prefectures.persistence.repositories.PrefectureRepository;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;

import java.util.List;

@UseCase
@RequiredArgsConstructor
public class ListPrefecturesUseCase {
    private final PrefectureRepository prefectureRepository;
    private final PrefectureMapper prefectureMapper;

    public List<PrefectureResponse> execute() {
        return prefectureRepository.findAllByActiveTrue()
                .stream()
                .map(prefectureMapper::mapToResponse)
                .toList();
    }
}
