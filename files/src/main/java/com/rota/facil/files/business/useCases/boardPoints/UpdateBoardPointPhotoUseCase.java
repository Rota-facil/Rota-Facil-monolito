package com.rota.facil.files.business.useCases.boardPoints;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.files.business.helpers.FindFileByIdHelper;
import com.rota.facil.files.business.helpers.FindBoardPointPhotoByIdHelper;
import com.rota.facil.files.business.helpers.ValidateImageHelper;
import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.files.http.dto.response.FileResponse;
import com.rota.facil.files.http.mappers.FileMapper;
import com.rota.facil.files.persistence.entities.BoardPointFilesEntity;
import com.rota.facil.files.persistence.entities.FileEntity;
import com.rota.facil.files.persistence.repositories.BoardPointFilesRepository;
import com.rota.facil.files.storage.FileStorage;
import com.rota.facil.places.business.helpers.boardpoints.FindBoardPointByIdHelper;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class UpdateBoardPointPhotoUseCase {
    private final FindFileByIdHelper findFileByIdHelper;
    private final FindBoardPointByIdHelper findBoardPointByIdHelper;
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

    @Transactional
    public FileResponse execute(UUID newBoardPointPhotoId, UUID boardPointId, UserEntity currentUser) {
        FileEntity newFileFound = this.findFileByIdHelper.execute(
                newBoardPointPhotoId,
                currentUser.getPrefecture().getId()
        );

        BoardPointEntity boardPointFound = this.findBoardPointByIdHelper.execute(
                boardPointId,
                currentUser.getPrefecture().getId()
        );

        BoardPointFilesEntity oldBoardPointPhotoFound = this.fileRepository
                .findByBoardPointIdAndPrefectureIdAndFileCategory(
                        boardPointId,
                        currentUser.getPrefecture().getId(),
                        FileCategory.BOARD_POINT_PHOTO
                )
                .orElse(null);

        if (oldBoardPointPhotoFound != null) {
            this.fileStorage.delete(oldBoardPointPhotoFound.getObjectKey());
            this.fileRepository.delete(oldBoardPointPhotoFound);
        }

        BoardPointFilesEntity newBoardPointPhoto = BoardPointFilesEntity
                .builder()
                .boardPoint(boardPointFound)
                .file(newFileFound)
                .build();
        newBoardPointPhoto.setFileCategory(FileCategory.BOARD_POINT_PHOTO);

        this.fileStorage.moveObject(newBoardPointPhoto.getObjectKey(), newBoardPointPhoto.generateObjectKey());

        return this.fileMapper.map(this.fileRepository.save(newBoardPointPhoto));
    }
}
