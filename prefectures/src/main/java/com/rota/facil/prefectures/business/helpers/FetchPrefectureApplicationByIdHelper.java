package com.rota.facil.prefectures.business.helpers;

import com.rota.facil.prefectures.http.exceptions.PrefectureApplicationNotFoundException;
import com.rota.facil.prefectures.persistence.entitites.PrefectureApplicationEntity;
import com.rota.facil.prefectures.persistence.repositories.PrefectureApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class FetchPrefectureApplicationByIdHelper {
    private final PrefectureApplicationRepository prefectureApplicationRepository;

    public PrefectureApplicationEntity execute(UUID applicationId) {
        return this.prefectureApplicationRepository.findById(applicationId)
                .orElseThrow(PrefectureApplicationNotFoundException::new);
    }
}
