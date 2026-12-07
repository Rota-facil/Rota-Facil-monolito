package com.rota.facil.files.http.controllers;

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
import com.rota.facil.files.business.useCases.routes.*;

@ExtendWith(MockitoExtension.class)
class HeatMapRouteControllerTest {
    @Mock UploadHeatMapRouteUseCase upload;
    @Mock ListHeatMapRoutesUseCase list;
    @Mock DeleteHeatMapRouteUseCase delete;
    @InjectMocks HeatMapRouteController controller;
    @Test void shouldListFiles() {
        var id = UUID.randomUUID();
        var response = new FileResponse(UUID.randomUUID(), "map.png", "https://example.com/map", FileCategory.HEAT_MAP, LocalDateTime.now());
        when(list.execute(id)).thenReturn(List.of(response));
        var result = controller.list(id);
        assertEquals(200, result.getStatusCode().value());
        assertEquals(List.of(response), result.getBody());
        verify(list).execute(id);
    }
    @Test void shouldDeleteFile() {
        var id = UUID.randomUUID();
        var result = controller.delete(id);
        assertEquals(204, result.getStatusCode().value());
        assertNull(result.getBody());
        verify(delete).execute(id);
    }
}
