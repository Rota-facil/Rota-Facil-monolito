package com.rota.facil.files.business.useCases;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.files.persistence.entities.FileEntity;
import com.rota.facil.files.persistence.repositories.FileRepository;
import com.rota.facil.files.storage.FileStorage;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@UseCase
@RequiredArgsConstructor
public class GenericUploadFileUseCase {
    private final FileRepository fileRepository;
    private final FileStorage fileStorage;

    public FileEntity execute(MultipartFile multipartFile, UserEntity currentUser) {
        FileEntity file = FileEntity.newFile(
                currentUser,
                currentUser.getPrefecture(),
                multipartFile.getOriginalFilename(),
                multipartFile.getContentType(),
                multipartFile.getSize(),
                FileCategory.GENERIC_FILE
        );

        this.fileStorage.upload(multipartFile, file.getObjectKey());
        return this.fileRepository.save(file);
    }
}
