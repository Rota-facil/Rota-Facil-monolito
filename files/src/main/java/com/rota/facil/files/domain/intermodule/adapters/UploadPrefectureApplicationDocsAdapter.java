package com.rota.facil.files.domain.intermodule.adapters;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.files.persistence.entities.PrefectureApplicationDocumentsEntity;
import com.rota.facil.files.persistence.repositories.PrefectureApplicationDocumentsRepository;
import com.rota.facil.files.storage.FileStorage;
import com.rota.facil.prefectures.business.helpers.FetchPrefectureApplicationByIdHelper;
import com.rota.facil.prefectures.domain.intermodule.ports.files.UploadPrefectureApplicationDocsPort;
import com.rota.facil.prefectures.persistence.entitites.PrefectureApplicationEntity;
import lombok.RequiredArgsConstructor;
import jakarta.persistence.EntityManager;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@UseCase
@RequiredArgsConstructor
public class UploadPrefectureApplicationDocsAdapter implements UploadPrefectureApplicationDocsPort {
    private final PrefectureApplicationDocumentsRepository prefectureApplicationDocumentsRepository;
    private final FetchPrefectureApplicationByIdHelper fetchPrefectureApplicationByIdHelper;
    private final FileStorage fileStorage;
    private final EntityManager entityManager;

    @Override
    public void execute(UUID applicationId, List<MultipartFile> files) {
        PrefectureApplicationEntity prefectureApplication = this.fetchPrefectureApplicationByIdHelper.execute(applicationId);

        List<PrefectureApplicationDocumentsEntity> prefectureApplicationDocuments = files
                .stream()
                .map(
                        file -> {
                            PrefectureApplicationDocumentsEntity prefectureApplicationDocument = PrefectureApplicationDocumentsEntity.builder()
                                    .originalFilename(file.getOriginalFilename())
                                    .fileSizeBytes(file.getSize())
                                    .mimeType(file.getContentType())
                                    .prefectureApplication(prefectureApplication)
                                    .build();
                            prefectureApplicationDocument.generateObjectKey();
                            return prefectureApplicationDocument;
                        }
                )
                .toList();

        List<PrefectureApplicationDocumentsEntity> saveds = this.prefectureApplicationDocumentsRepository.saveAll(prefectureApplicationDocuments);

        Map<String, MultipartFile> originalFilenameMultipartFileMap = files
                .stream()
                .collect(
                        Collectors.toMap(
                                MultipartFile::getOriginalFilename,
                                multipartFile -> multipartFile
                        )
                );

        saveds.forEach(
                document -> this.fileStorage.upload(
                        originalFilenameMultipartFileMap.get(document.getOriginalFilename()),
                        document.getObjectKey()
                )
        );
    }
}
