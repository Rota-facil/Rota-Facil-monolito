package com.rota.facil.files.business.useCases.institutions;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.files.business.helpers.FindFileByIdHelper;
import com.rota.facil.files.business.helpers.FindInstitutionPhotoByIdHelper;
import com.rota.facil.files.business.helpers.ValidateImageHelper;
import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.files.http.dto.response.FileResponse;
import com.rota.facil.files.http.mappers.FileMapper;
import com.rota.facil.files.persistence.entities.FileEntity;
import com.rota.facil.files.persistence.entities.InstitutionFilesEntity;
import com.rota.facil.files.persistence.repositories.InstitutionFilesRepository;
import com.rota.facil.files.storage.FileStorage;
import com.rota.facil.places.business.helpers.institutions.FindInstitutionByIdHelper;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class UpdateInstitutionPhotoUseCase {
    private final FindInstitutionByIdHelper findInstitutionByIdHelper;
    private final FindInstitutionPhotoByIdHelper findInstitutionPhotoByIdHelper;
    private final FindFileByIdHelper findFileByIdHelper;
    private final ValidateImageHelper validateImageHelper;
    private final InstitutionFilesRepository institutionFilesRepository;
    private final FileStorage fileStorage;
    private final FileMapper fileMapper;

    @Transactional
    public FileResponse execute(UUID institutionId, UUID photoId, MultipartFile newPhoto, UserEntity currentUser) {
        UUID prefectureId = currentUser.getPrefecture().getId();

        this.validateImageHelper.execute(newPhoto);

        InstitutionFilesEntity photo = this.findInstitutionPhotoByIdHelper.execute(photoId, institutionId, prefectureId);
        this.fileStorage.delete(photo.getObjectKey());

        photo.update(newPhoto.getOriginalFilename(), newPhoto.getContentType(), newPhoto.getSize());
        this.fileStorage.upload(newPhoto, photo.getObjectKey());

        return this.fileMapper.map(this.institutionFilesRepository.save(photo));
    }

    @Transactional
    public FileResponse execute(UUID newInstitutionPhotoId, UUID institutionId, UserEntity currentUser) {
        FileEntity newFileFound = this.findFileByIdHelper.execute(newInstitutionPhotoId, currentUser.getPrefecture().getId());

        InstitutionEntity institutionFound = this.findInstitutionByIdHelper.execute(institutionId, currentUser.getPrefecture().getId());

        InstitutionFilesEntity oldInstitutionPhotoFound = this.institutionFilesRepository.findPhotoByInstitutionIdAndPrefectureId(institutionId, currentUser.getPrefecture().getId())
                .orElse(null);

        if (oldInstitutionPhotoFound != null) {
            this.fileStorage.delete(oldInstitutionPhotoFound.getObjectKey());
            this.institutionFilesRepository.delete(oldInstitutionPhotoFound);
        }

        InstitutionFilesEntity newInstitutionPhoto = InstitutionFilesEntity
                .builder()
                .institution(institutionFound)
                .file(newFileFound)
                .build();
        newInstitutionPhoto.setFileCategory(FileCategory.INSTITUTION_PHOTO);

        this.fileStorage.moveObject(newInstitutionPhoto.getObjectKey(), newInstitutionPhoto.generateObjectKey());

        return this.fileMapper.map(this.institutionFilesRepository.save(newInstitutionPhoto));
    }
}
