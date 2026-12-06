package com.rota.facil.files.business.helpers;
import com.rota.facil.files.persistence.entities.FileEntity;
import com.rota.facil.files.persistence.repositories.FileRepository;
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
class FindFileByIdHelperTest {
    @Mock private FileRepository repository;
    @InjectMocks private FindFileByIdHelper helper;
    @Test void shouldReturnExistingFile() {
        UUID id = UUID.randomUUID(), ownerId = UUID.randomUUID(), prefectureId = UUID.randomUUID();
        FileEntity entity = FileEntity.builder().id(id).build();
        when(repository.findByIdAndPrefectureId(id, prefectureId)).thenReturn(Optional.of(entity));
        var result = helper.execute(id, prefectureId);
        assertSame(entity, result);
        assertEquals(id, result.getId());
        verify(repository).findByIdAndPrefectureId(id, prefectureId);
    }
    @Test void shouldThrowWhenFileIsMissing() {
        UUID id = UUID.randomUUID(), ownerId = UUID.randomUUID(), prefectureId = UUID.randomUUID();
        when(repository.findByIdAndPrefectureId(id, prefectureId)).thenReturn(Optional.empty());
        assertThrows(FileNotFoundException.class, () -> helper.execute(id, prefectureId));
        verify(repository).findByIdAndPrefectureId(id, prefectureId);
    }
}
