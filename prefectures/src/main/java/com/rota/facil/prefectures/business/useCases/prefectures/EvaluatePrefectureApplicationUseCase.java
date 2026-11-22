package com.rota.facil.prefectures.business.useCases.prefectures;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.prefectures.business.helpers.CreatePrefectureHelper;
import com.rota.facil.prefectures.http.dto.request.prefecture.application.EvaluatePrefectureApplicationRequest;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.PrefectureApplicationResponse;
import com.rota.facil.prefectures.http.exceptions.PrefectureApplicationNotFoundException;
import com.rota.facil.prefectures.persistence.entitites.PrefectureApplicationEntity;
import com.rota.facil.prefectures.persistence.mappers.PrefectureApplicationMapper;
import com.rota.facil.prefectures.persistence.repositories.PrefectureApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class EvaluatePrefectureApplicationUseCase {
    private final CreatePrefectureHelper createPrefectureHelper;
    private final PrefectureApplicationRepository prefectureApplicationRepository;
    private final PrefectureApplicationMapper prefectureApplicationMapper;

    @Transactional
    public PrefectureApplicationResponse execute(UUID applicationId, EvaluatePrefectureApplicationRequest request) {
        PrefectureApplicationEntity prefectureApplicationFound = this.prefectureApplicationRepository.findById(applicationId)
                .orElseThrow(PrefectureApplicationNotFoundException::new);

        if (prefectureApplicationFound.isApproved()) return this.prefectureApplicationMapper.map(prefectureApplicationFound);

        prefectureApplicationFound.setStatus(request.status());
        prefectureApplicationFound.setRejectionReason(null);

        if (prefectureApplicationFound.isRejected()) prefectureApplicationFound.setRejectionReason(request.reasonOfRejection());

        PrefectureApplicationEntity saved = this.prefectureApplicationRepository.save(prefectureApplicationFound);

        if (saved.isApproved()) this.createPrefectureHelper.execute(this.prefectureApplicationMapper.mapToCreatePrefecture(saved));

        return this.prefectureApplicationMapper.map(saved);
    }
}
