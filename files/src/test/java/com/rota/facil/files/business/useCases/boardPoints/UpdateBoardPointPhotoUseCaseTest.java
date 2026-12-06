package com.rota.facil.files.business.useCases.boardPoints;

import java.util.*;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.rota.facil.files.business.helpers.*;
import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.files.http.dto.response.FileResponse;
import com.rota.facil.files.http.exceptions.FileNotFoundException;
import com.rota.facil.files.http.mappers.FileMapper;
import com.rota.facil.files.persistence.entities.*;
import com.rota.facil.files.persistence.repositories.*;
import com.rota.facil.files.storage.FileStorage;
import com.rota.facil.files.fixture.UploadFileFixture;
import com.rota.facil.files.business.helpers.FindFileByIdHelper;
import com.rota.facil.files.business.helpers.FindBoardPointPhotoByIdHelper;
import com.rota.facil.places.business.helpers.boardpoints.FindBoardPointByIdHelper;

@ExtendWith(MockitoExtension.class)
class UpdateBoardPointPhotoUseCaseTest {
    @Mock FindFileByIdHelper findFileByIdHelper;
    @Mock FindBoardPointByIdHelper findBoardPointByIdHelper;
    @Mock FindBoardPointPhotoByIdHelper findBoardPointPhotoByIdHelper;
    @Mock ValidateImageHelper validateImageHelper;
    @Mock BoardPointFilesRepository fileRepository;
    @Mock FileStorage fileStorage;
    @Mock FileMapper fileMapper;
    @InjectMocks UpdateBoardPointPhotoUseCase useCase;

    @Test
    void shouldUpdatePhotoSuccessfully() {
        var user = UploadFileFixture.user();
        var ownerId = UUID.randomUUID();
        var photoId = UUID.randomUUID();
        var prefectureId = user.getPrefecture().getId();
        var file = FileEntity.builder().id(photoId).originalFilename("old.png").objectKey("photos/old.png").fileCategory(FileCategory.BOARD_POINT_PHOTO).createdAt(LocalDateTime.of(2026,1,1,12,0)).build();
        var photo = BoardPointFilesEntity.builder().id(photoId).file(file).build();
        var upload = UploadFileFixture.photo();
        when(findBoardPointPhotoByIdHelper.execute(photoId, ownerId, prefectureId)).thenReturn(photo);
        when(fileRepository.save(photo)).thenReturn(photo);
        var response = new FileResponse(photoId, upload.getOriginalFilename(), "https://example.com/photo", FileCategory.BOARD_POINT_PHOTO, file.getCreatedAt());
        when(fileMapper.map(photo)).thenReturn(response);
        var result = useCase.execute(ownerId, photoId, upload, user);
        assertEquals(upload.getOriginalFilename(), file.getOriginalFilename());
        assertEquals(upload.getContentType(), file.getMimeType());
        assertEquals(upload.getSize(), file.getFileSizeBytes().longValue());
        assertEquals(photoId, result.id());
        assertEquals(file.getOriginalFilename(), result.originalFilename());
        assertEquals(file.getFileCategory(), result.fileCategory());
        assertEquals(file.getCreatedAt(), result.createdAt());
        assertEquals(response.url(), result.url());
        verify(fileMapper).map(photo);
        verify(validateImageHelper).execute(upload);
        verify(findBoardPointPhotoByIdHelper).execute(photoId, ownerId, prefectureId);
        verify(fileStorage).delete("photos/old.png");
        verify(fileStorage).upload(upload, "photos/old.png");
        verify(fileRepository).save(photo);
    }

    @Test
    void shouldPropagateFileNotFound() {
        var user = UploadFileFixture.user();
        var ownerId = UUID.randomUUID();
        var photoId = UUID.randomUUID();
        var prefectureId = user.getPrefecture().getId();
        var upload = UploadFileFixture.photo();
        when(findBoardPointPhotoByIdHelper.execute(photoId, ownerId, prefectureId)).thenThrow(new FileNotFoundException());
        assertThrows(FileNotFoundException.class, () -> useCase.execute(ownerId, photoId, upload, user));
        verify(validateImageHelper).execute(upload);
        verify(findBoardPointPhotoByIdHelper).execute(photoId, ownerId, prefectureId);
        verifyNoInteractions(fileStorage, fileRepository, fileMapper);
    }
}
