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

@ExtendWith(MockitoExtension.class)
class ListBoardPointPhotosUseCaseTest {
    @Mock BoardPointFilesRepository repository;
    @Mock FileMapper mapper;
    @InjectMocks ListBoardPointPhotosUseCase useCase;

    @Test
    void shouldListPhotoSuccessfully() {
        var user = UploadFileFixture.user();
        var ownerId = UUID.randomUUID();
        var photoId = UUID.randomUUID();
        var prefectureId = user.getPrefecture().getId();
        var file = FileEntity.builder().id(photoId).originalFilename("old.png").objectKey("photos/old.png").fileCategory(FileCategory.BOARD_POINT_PHOTO).createdAt(LocalDateTime.of(2026,1,1,12,0)).build();
        var photo = BoardPointFilesEntity.builder().id(photoId).file(file).build();
        var response = new FileResponse(photoId, file.getOriginalFilename(), "https://example.com/photo", FileCategory.BOARD_POINT_PHOTO, file.getCreatedAt());
        when(mapper.map(photo)).thenReturn(response);
        when(repository.findAllByBoardPointIdAndPrefectureIdAndFileCategory(ownerId, prefectureId, FileCategory.BOARD_POINT_PHOTO)).thenReturn(List.of(photo));
        var results = useCase.execute(ownerId, user);
        assertEquals(1, results.size());
        var result = results.get(0);
        assertEquals(photoId, result.id());
        assertEquals(file.getOriginalFilename(), result.originalFilename());
        assertEquals(file.getFileCategory(), result.fileCategory());
        assertEquals(file.getCreatedAt(), result.createdAt());
        assertEquals(response.url(), result.url());
        verify(mapper).map(photo);
        verify(repository).findAllByBoardPointIdAndPrefectureIdAndFileCategory(ownerId, prefectureId, FileCategory.BOARD_POINT_PHOTO);
    }

    @Test
    void shouldReturnEmptyList() {
        var user = UploadFileFixture.user();
        var ownerId = UUID.randomUUID();
        var photoId = UUID.randomUUID();
        var prefectureId = user.getPrefecture().getId();
        when(repository.findAllByBoardPointIdAndPrefectureIdAndFileCategory(ownerId, prefectureId, FileCategory.BOARD_POINT_PHOTO)).thenReturn(List.of());
        assertTrue(useCase.execute(ownerId, user).isEmpty());
        verify(repository).findAllByBoardPointIdAndPrefectureIdAndFileCategory(ownerId, prefectureId, FileCategory.BOARD_POINT_PHOTO);
        verifyNoInteractions(mapper);
    }
}
