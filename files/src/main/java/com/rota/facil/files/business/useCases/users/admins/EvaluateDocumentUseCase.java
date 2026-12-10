package com.rota.facil.files.business.useCases.users.admins;

import com.rota.facil.messaging.send.DocumentEvaluatedEventSend;
import com.rota.facil.annotations.UseCase;
import com.rota.facil.files.domain.enums.FileValidationStatus;
import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.messaging.events.internal.DocumentEvaluatedEvent;
import com.rota.facil.files.http.dto.response.FileWithValidationResponse;
import com.rota.facil.files.http.exceptions.FileNotFoundException;
import com.rota.facil.files.http.mappers.FileMapper;
import com.rota.facil.files.persistence.entities.FileWithValidationEntity;
import com.rota.facil.files.persistence.repositories.FileWithValidationRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class EvaluateDocumentUseCase {
    private final FileWithValidationRepository fileWithValidationRepository;
    private final FileMapper fileMapper;
    private final DocumentEvaluatedEventSend documentEvaluatedEventSend;

    @Transactional
    public FileWithValidationResponse execute(UUID documentId, FileValidationStatus fileValidationStatus, UserEntity currentUser) {
        FileWithValidationEntity fileFound = this.fileWithValidationRepository.findByIdAndPrefectureId(documentId, currentUser.getPrefecture().getId())
                .orElseThrow(FileNotFoundException::new);

        fileFound.setValidationStatus(fileValidationStatus);

        FileWithValidationEntity savedFile = this.fileWithValidationRepository.save(fileFound);
        UserEntity documentOwner = savedFile.getCreator();

        if (documentOwner != null
                && documentOwner.getEmail() != null
                && !documentOwner.getEmail().isBlank()
                && (savedFile.getFileCategory() == FileCategory.CNH
                || savedFile.getFileCategory() == FileCategory.ENROLLMENT_CERTIFICATE)) {
            String documentType = savedFile.getFileCategory() == FileCategory.CNH
                    ? "CNH"
                    : savedFile.getFileCategory() == FileCategory.ENROLLMENT_CERTIFICATE
                    ? "matrícula escolar"
                    : "documento";

            documentEvaluatedEventSend.execute(new DocumentEvaluatedEvent(
                    documentOwner.getName(),
                    documentOwner.getEmail(),
                    documentType,
                    fileValidationStatus.name()
            ));
        }

        return this.fileMapper.map(savedFile);
    }
}
