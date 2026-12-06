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
class ListHeatMapRoutesUseCaseTest {
    @Mock RouteFilesRepository repository;
    @Mock FileMapper mapper;
    @InjectMocks ListHeatMapRoutesUseCase useCase;
    @Test void shouldListMappedFiles() {
        var routeId = UUID.randomUUID();
        var file = RouteFilesEntity.builder().id(UUID.randomUUID()).file(FileEntity.builder().originalFilename("map.png").build()).build();
        var response = new FileResponse(file.getId(), file.getOriginalFilename(), "https://example.com/map", FileCategory.HEAT_MAP, LocalDateTime.now());
        when(repository.findAllByRouteIdOrderByFileCreatedAtDesc(routeId)).thenReturn(List.of(file));
        when(mapper.map(file)).thenReturn(response);
        assertEquals(List.of(response), useCase.execute(routeId));
        verify(repository).findAllByRouteIdOrderByFileCreatedAtDesc(routeId);
        verify(mapper).map(file);
    }
    @Test void shouldReturnEmptyList() {
        var routeId = UUID.randomUUID();
        when(repository.findAllByRouteIdOrderByFileCreatedAtDesc(routeId)).thenReturn(List.of());
        assertTrue(useCase.execute(routeId).isEmpty());
        verify(repository).findAllByRouteIdOrderByFileCreatedAtDesc(routeId);
        verifyNoInteractions(mapper);
    }
}
