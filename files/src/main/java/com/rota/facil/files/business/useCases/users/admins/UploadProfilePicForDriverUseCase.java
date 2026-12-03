package com.rota.facil.files.business.useCases.users.admins;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.files.business.helpers.FindFileByIdHelper;
import com.rota.facil.files.business.helpers.UploadProfilePicHelper;
import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.files.http.dto.response.FileResponse;
import com.rota.facil.files.http.mappers.FileMapper;
import com.rota.facil.files.persistence.entities.FileEntity;
import com.rota.facil.files.persistence.repositories.FileRepository;
import com.rota.facil.files.storage.FileStorage;
import com.rota.facil.users.http.exceptions.UserNotFoundExceptions;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class UploadProfilePicForDriverUseCase {
    private final UserRepository userRepository;
    private final FindFileByIdHelper findFileByIdHelper;
    private final FileRepository fileRepository;
    private final FileStorage fileStorage;
    private final UploadProfilePicHelper uploadProfilePicHelper;
    private final FileMapper fileMapper;

    public FileResponse execute(UserEntity currentUser, UUID driverId, MultipartFile file) {
        UserEntity driverFound = this.userRepository.findByIdAndPrefectureIdActive(
                driverId, currentUser.getPrefecture().getId()
        ).orElseThrow(UserNotFoundExceptions::new);

        return this.fileMapper.map(this.uploadProfilePicHelper.execute(driverFound, file));
    }

    public FileResponse execute(UserEntity currentUser, UUID driverId, UUID profilePicId) {
        UserEntity driverFound = this.userRepository.findByIdAndPrefectureIdActive(
                driverId, currentUser.getPrefecture().getId()
        ).orElseThrow(UserNotFoundExceptions::new);

        FileEntity profilePicFound = this.findFileByIdHelper.execute(profilePicId, currentUser.getPrefecture().getId());

        FileEntity oldProfilePic = this.fileRepository.findByCreatorIdAndPrefectureIdAndFileCategory(
                driverId,
                currentUser.getPrefecture().getId(),
                FileCategory.PROFILE_PIC
        ).orElse(null);

        if (oldProfilePic != null && !oldProfilePic.getId().equals(profilePicId)) {
            this.fileStorage.delete(oldProfilePic.getObjectKey());
            this.fileRepository.delete(oldProfilePic);
        }

        String oldObjectKey = profilePicFound.getObjectKey();
        profilePicFound.setCreator(driverFound);
        profilePicFound.setFileCategory(FileCategory.PROFILE_PIC);
        this.fileStorage.moveObject(oldObjectKey, profilePicFound.generateObjectKey());

        return this.fileMapper.map(this.fileRepository.save(profilePicFound));
    }
}
