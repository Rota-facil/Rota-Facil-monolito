package com.rota.facil.files.business.useCases.routes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static com.rota.facil.files.fixture.UploadFileFixture.*;
import com.rota.facil.files.persistence.entities.*;
import com.rota.facil.files.persistence.repositories.*;
import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.files.storage.FileStorage;
import com.rota.facil.files.http.mappers.FileMapper;
import com.rota.facil.files.http.dto.response.FileResponse;
import com.rota.facil.files.business.helpers.*;
import java.util.*;

import com.rota.facil.journey.persistence.entities.RouteEntity;
import com.rota.facil.journey.business.helpers.routes.FindRouteByIdHelper;
@ExtendWith(MockitoExtension.class)
class UploadHeatMapRouteUseCaseTest {
    @Mock FindRouteByIdHelper finder;
    
    @Mock RouteFilesRepository repository;
    @Mock FileStorage storage;
    @Mock FileMapper mapper;
    @InjectMocks UploadHeatMapRouteUseCase useCase;
    @Test void uploadsAndMapsPersistedFile() {
        var user = user(); var file = photo(); var id = UUID.randomUUID();
        var target = RouteEntity.builder().id(id).name("ABC123").build();
        when(finder.execute(id)).thenReturn(target);
        
        when(repository.save(any(RouteFilesEntity.class))).thenAnswer(i -> {
            RouteFilesEntity saved = i.getArgument(0); saved.setId(UUID.randomUUID()); return saved;
        });
        when(mapper.map(any(RouteFilesEntity.class))).thenAnswer(i -> {
            RouteFilesEntity saved = i.getArgument(0);
            return new FileResponse(saved.getId(),saved.getOriginalFilename(),"https://example.com/photo",saved.getFileCategory(),null);
        });
        var result = useCase.execute(id,file,user);
        var captor = ArgumentCaptor.forClass(RouteFilesEntity.class);
        verify(repository).save(captor.capture());
        var saved = captor.getValue();
        assertSame(target,saved.getRoute());
        assertSame(user,saved.getFile().getCreator());
        assertEquals(file.getOriginalFilename(),saved.getOriginalFilename());
        assertEquals(file.getContentType(),saved.getFile().getMimeType());
        assertEquals(file.getSize(),saved.getFile().getFileSizeBytes().longValue());
        assertEquals(FileCategory.HEAT_MAP,saved.getFileCategory());
        assertEquals(saved.getId(),result.id());
        assertEquals(file.getOriginalFilename(),result.originalFilename());
        assertEquals(FileCategory.HEAT_MAP,result.fileCategory());
        assertEquals("https://example.com/photo",result.url());
        verify(storage).upload(file,saved.getObjectKey());
        verify(mapper).map(saved);
        
    }
    @Test void doesNotUploadWhenLookupFails() {
        var user = user(); var file = photo(); var id = UUID.randomUUID();
        var failure = new IllegalStateException("not found");
        when(finder.execute(id)).thenThrow(failure);
        assertSame(failure,assertThrows(IllegalStateException.class,()->useCase.execute(id,file,user)));
        verifyNoInteractions(repository,storage,mapper);
    }
}
