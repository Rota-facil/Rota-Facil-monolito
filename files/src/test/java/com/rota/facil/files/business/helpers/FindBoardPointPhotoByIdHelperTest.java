package com.rota.facil.files.business.helpers;
import com.rota.facil.files.persistence.entities.BoardPointFilesEntity;
import com.rota.facil.files.persistence.repositories.BoardPointFilesRepository;
import com.rota.facil.files.http.exceptions.FileNotFoundException;
import com.rota.facil.files.domain.enums.FileCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class FindBoardPointPhotoByIdHelperTest {
    @Mock private BoardPointFilesRepository repository;
    @InjectMocks private FindBoardPointPhotoByIdHelper helper;
    @Test void shouldReturnExistingFile() {
        UUID id = UUID.randomUUID(), ownerId = UUID.randomUUID(), prefectureId = UUID.randomUUID();
        BoardPointFilesEntity entity = BoardPointFilesEntity.builder().id(id).build();
        when(repository.findByIdAndBoardPointIdAndPrefectureAndFileCategory(id, ownerId, prefectureId, FileCategory.BOARD_POINT_PHOTO)).thenReturn(Optional.of(entity));
        var result = helper.execute(id, ownerId, prefectureId);
        assertSame(entity, result);
        assertEquals(id, result.getId());
        verify(repository).findByIdAndBoardPointIdAndPrefectureAndFileCategory(id, ownerId, prefectureId, FileCategory.BOARD_POINT_PHOTO);
    }
    @Test void shouldThrowWhenFileIsMissing() {
        UUID id = UUID.randomUUID(), ownerId = UUID.randomUUID(), prefectureId = UUID.randomUUID();
        when(repository.findByIdAndBoardPointIdAndPrefectureAndFileCategory(id, ownerId, prefectureId, FileCategory.BOARD_POINT_PHOTO)).thenReturn(Optional.empty());
        assertThrows(FileNotFoundException.class, () -> helper.execute(id, ownerId, prefectureId));
        verify(repository).findByIdAndBoardPointIdAndPrefectureAndFileCategory(id, ownerId, prefectureId, FileCategory.BOARD_POINT_PHOTO);
    }
}
