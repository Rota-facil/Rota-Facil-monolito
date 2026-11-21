package com.rota.facil.prefectures.business.useCases.prefectures;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.prefectures.domain.intermodule.ports.files.UploadPrefectureApplicationDocsPort;
import com.rota.facil.prefectures.http.dto.request.prefecture.application.CreatePrefectureApplicationRequest;
import com.rota.facil.prefectures.http.dto.response.prefecture.application.CreatePrefectureApplicationResponse;
import com.rota.facil.prefectures.persistence.entitites.PrefectureApplicationEntity;
import com.rota.facil.prefectures.persistence.mappers.PrefectureApplicationMapper;
import com.rota.facil.prefectures.persistence.repositories.PrefectureApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@UseCase
@RequiredArgsConstructor
public class CreatePrefectureApplicationUseCase {
    private final PrefectureApplicationRepository prefectureApplicationRepository;
    private final PrefectureApplicationMapper prefectureApplicationMapper;
    private final UploadPrefectureApplicationDocsPort uploadPrefectureApplicationDocsPort;

    @Transactional
    public CreatePrefectureApplicationResponse execute(CreatePrefectureApplicationRequest request, List<MultipartFile> files) {
        PrefectureApplicationEntity preSaved = this.prefectureApplicationMapper.map(request);
        PrefectureApplicationEntity saved = this.prefectureApplicationRepository.save(preSaved);

        this.uploadPrefectureApplicationDocsPort.execute(saved.getId(), files);

        return this.prefectureApplicationMapper.mapCreate(saved);
    }
}
