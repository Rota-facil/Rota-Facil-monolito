package com.rota.facil.files.business.useCases.boardPoints;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.files.business.helpers.FindBoardPointPhotoByIdHelper;
import com.rota.facil.files.business.helpers.ValidateImageHelper;
import com.rota.facil.files.http.dto.response.FileResponse;
import com.rota.facil.files.http.mappers.FileMapper;
import com.rota.facil.files.persistence.entities.BoardPointFilesEntity;
import com.rota.facil.files.persistence.repositories.BoardPointFilesRepository;
import com.rota.facil.files.storage.FileStorage;
import com.rota.facil.places.business.helpers.boardpoints.FindBoardPointByIdHelper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class UpdateBoardPointPhotoUseCase {
    private final FindBoardPointPhotoByIdHelper findBoardPointPhotoByIdHelper;
    private final ValidateImageHelper validateImageHelper;
    private final BoardPointFilesRepository fileRepository;
    private final FileStorage fileStorage;
    private final FileMapper fileMapper;

    @Transactional
    public FileResponse execute(UUID boardPointId, UUID photoId, MultipartFile newPhoto, UserEntity currentUser) {
        UUID prefectureId = currentUser.getPrefecture().getId();

        this.validateImageHelper.execute(newPhoto);

        BoardPointFilesEntity photo = this.findBoardPointPhotoByIdHelper.execute(photoId, boardPointId, prefectureId);

        this.fileStorage.delete(photo.getObjectKey());

        photo.update(newPhoto.getOriginalFilename(), newPhoto.getContentType(), newPhoto.getSize());
        this.fileStorage.upload(newPhoto, photo.getObjectKey());

        return this.fileMapper.map(this.fileRepository.save(photo));
    }
}
