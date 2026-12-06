package com.rota.facil.files.business.useCases.routes;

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
class DeleteHeatMapRouteUseCaseTest {
    @Mock RouteFilesRepository repository;
    @Mock FileStorage storage;
    @InjectMocks DeleteHeatMapRouteUseCase useCase;
    @Test void shouldDeleteExistingFile() {
        var id = UUID.randomUUID();
        var file = RouteFilesEntity.builder().id(id).file(FileEntity.builder().objectKey("heat-map/key").build()).build();
        when(repository.findById(id)).thenReturn(Optional.of(file));
        useCase.execute(id);
        var order = inOrder(storage, repository);
        order.verify(storage).delete("heat-map/key");
        order.verify(repository).delete(file);
    }
    @Test void shouldIgnoreMissingFile() {
        var id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());
        useCase.execute(id);
        verify(repository).findById(id);
        verify(repository, never()).delete(any());
        verifyNoInteractions(storage);
    }
}
