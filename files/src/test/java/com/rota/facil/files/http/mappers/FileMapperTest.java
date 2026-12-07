package com.rota.facil.files.http.mappers;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.*;
import java.time.LocalDateTime;
import com.rota.facil.files.domain.enums.*;
import com.rota.facil.files.persistence.entities.*;
import com.rota.facil.files.fixture.UploadFileFixture;
import com.rota.facil.files.http.dto.response.*;
import com.rota.facil.files.http.mappers.FileMapper;
import com.rota.facil.files.http.exceptions.FileNotFoundException;
import com.rota.facil.files.persistence.repositories.*;
import com.rota.facil.files.storage.FileStorage;

@ExtendWith(MockitoExtension.class)
class FileMapperTest {
    @Mock FileStorage storage;
    @InjectMocks FileMapper mapper;
    @Test void shouldMapFile() {
        var file = FileEntity.builder().id(UUID.randomUUID()).originalFilename("foto.png").objectKey("key").fileCategory(FileCategory.PROFILE_PIC).createdAt(LocalDateTime.now()).build();
        when(storage.createTemporaryUrl("key")).thenReturn("https://example.com/file");
        var result = mapper.map(file);
        assertEquals(file.getId(), result.id());
        assertEquals(file.getOriginalFilename(), result.originalFilename());
        assertEquals(file.getFileCategory(), result.fileCategory());
        assertEquals(file.getCreatedAt(), result.createdAt());
        assertEquals("https://example.com/file", result.url());
        verify(storage).createTemporaryUrl("key");
    }
    @Test void shouldPropagateStorageFailure() {
        var file = FileEntity.builder().objectKey("key").build();
        when(storage.createTemporaryUrl("key")).thenThrow(new IllegalStateException("storage unavailable"));
        assertThrows(IllegalStateException.class, () -> mapper.map(file));
        verify(storage).createTemporaryUrl("key");
    }
}
