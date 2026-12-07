package com.rota.facil.files.business.helpers;
import com.rota.facil.files.persistence.entities.InstitutionFilesEntity;
import com.rota.facil.files.persistence.repositories.InstitutionFilesRepository;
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
class FindInstitutionPhotoByIdHelperTest {
    @Mock private InstitutionFilesRepository repository;
    @InjectMocks private FindInstitutionPhotoByIdHelper helper;
    @Test void shouldReturnExistingFile() {
        UUID id = UUID.randomUUID(), ownerId = UUID.randomUUID(), prefectureId = UUID.randomUUID();
        InstitutionFilesEntity entity = InstitutionFilesEntity.builder().id(id).build();
        when(repository.findByIdAndInstitutionIdAndPrefectureAndFileCategory(id, ownerId, prefectureId, FileCategory.INSTITUTION_PHOTO)).thenReturn(Optional.of(entity));
        var result = helper.execute(id, ownerId, prefectureId);
        assertSame(entity, result);
        assertEquals(id, result.getId());
        verify(repository).findByIdAndInstitutionIdAndPrefectureAndFileCategory(id, ownerId, prefectureId, FileCategory.INSTITUTION_PHOTO);
    }
    @Test void shouldThrowWhenFileIsMissing() {
        UUID id = UUID.randomUUID(), ownerId = UUID.randomUUID(), prefectureId = UUID.randomUUID();
        when(repository.findByIdAndInstitutionIdAndPrefectureAndFileCategory(id, ownerId, prefectureId, FileCategory.INSTITUTION_PHOTO)).thenReturn(Optional.empty());
        assertThrows(FileNotFoundException.class, () -> helper.execute(id, ownerId, prefectureId));
        verify(repository).findByIdAndInstitutionIdAndPrefectureAndFileCategory(id, ownerId, prefectureId, FileCategory.INSTITUTION_PHOTO);
    }
}
