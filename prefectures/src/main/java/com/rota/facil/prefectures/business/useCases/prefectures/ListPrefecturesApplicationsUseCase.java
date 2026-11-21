package com.rota.facil.prefectures.business.useCases.prefectures;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.PrefectureApplicationResponse;
import com.rota.facil.prefectures.persistence.mappers.PrefectureApplicationMapper;
import com.rota.facil.prefectures.persistence.repositories.PrefectureApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@UseCase
@RequiredArgsConstructor
public class ListPrefecturesApplicationsUseCase {
    private final PrefectureApplicationRepository prefectureApplicationRepository;
    private final PrefectureApplicationMapper prefectureApplicationMapper;

    public Page<PrefectureApplicationResponse> execute(Pageable pageable) {
        return this.prefectureApplicationRepository.findAll(pageable)
                .map(this.prefectureApplicationMapper::map);
    }
}
