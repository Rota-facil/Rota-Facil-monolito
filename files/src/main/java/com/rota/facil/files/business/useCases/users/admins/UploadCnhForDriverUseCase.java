package com.rota.facil.files.business.useCases.users.admins;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.files.business.helpers.FindFileByIdHelper;
import com.rota.facil.files.business.helpers.UploadCnhHelper;
import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.files.http.dto.response.FileResponse;
import com.rota.facil.files.http.dto.response.FileWithValidationResponse;
import com.rota.facil.files.http.mappers.FileMapper;
import com.rota.facil.files.persistence.entities.FileEntity;
import com.rota.facil.files.persistence.entities.FileWithValidationEntity;
import com.rota.facil.files.persistence.repositories.FileRepository;
import com.rota.facil.files.persistence.repositories.FileWithValidationRepository;
import com.rota.facil.files.storage.FileStorage;
import com.rota.facil.users.http.exceptions.UserNotFoundExceptions;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class UploadCnhForDriverUseCase {
    private final UserRepository userRepository;
    private final UploadCnhHelper uploadCnhHelper;
    private final FileStorage fileStorage;
    private final FileRepository fileRepository;
    private final FileWithValidationRepository fileWithValidationRepository;
    private final FindFileByIdHelper findFileByIdHelper;
    private final FileMapper fileMapper;

    public FileWithValidationResponse execute(UserEntity currentUser, UUID driverId, MultipartFile file) {
        UserEntity driverFound = this.userRepository.findByIdAndPrefectureIdActive(driverId, currentUser.getPrefecture().getId())
                .orElseThrow(UserNotFoundExceptions::new);

        return this.fileMapper.map(
                this.uploadCnhHelper.execute(driverFound, file)
        );
    }

    public FileWithValidationResponse execute(UserEntity currentUser, UUID driverId, UUID cnhFileId) {
        UserEntity driverFound = this.userRepository.findByIdAndPrefectureIdActive(driverId, currentUser.getPrefecture().getId())
                .orElseThrow(UserNotFoundExceptions::new);


        FileEntity cnhFileFound = this.findFileByIdHelper.execute(cnhFileId, currentUser.getPrefecture().getId());

        FileWithValidationEntity oldCnh = this.fileWithValidationRepository
                .findCNHByUserIdAndPrefectureId(driverId, currentUser.getPrefecture().getId())
                .orElse(null);

        if (oldCnh != null && oldCnh.getId().equals(cnhFileId)) {
            return this.fileMapper.map(oldCnh);
        }

        if (oldCnh != null && !oldCnh.getId().equals(cnhFileId)) {
            this.fileStorage.delete(oldCnh.getObjectKey());
            this.fileWithValidationRepository.delete(oldCnh);
        }

        String oldObjectKey = cnhFileFound.getObjectKey();
        cnhFileFound.setCreator(driverFound);
        cnhFileFound.setFileCategory(FileCategory.CNH);

        FileWithValidationEntity cnhWithValidation = FileWithValidationEntity
                .builder()
                .file(cnhFileFound)
                .build();

        this.fileStorage.moveObject(oldObjectKey, cnhWithValidation.generateObjectKey());

        return this.fileMapper.map(this.fileWithValidationRepository.save(cnhWithValidation));
    }
}
