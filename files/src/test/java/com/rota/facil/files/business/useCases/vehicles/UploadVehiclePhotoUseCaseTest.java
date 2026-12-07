package com.rota.facil.files.business.useCases.vehicles;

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

import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import com.rota.facil.vehicles.business.helpers.FindVehicleByIdHelper;
@ExtendWith(MockitoExtension.class)
class UploadVehiclePhotoUseCaseTest {
    @Mock FindVehicleByIdHelper finder;
    @Mock ValidateImageHelper validator;
    @Mock FindFileByIdHelper findFile;
    @Mock VehicleFilesRepository repository;
    @Mock FileStorage storage;
    @Mock FileMapper mapper;
    @InjectMocks UploadVehiclePhotoUseCase useCase;
    @Test void uploadsAndMapsPersistedFile() {
        var user = user(); var file = photo(); var id = UUID.randomUUID();
        var target = VehicleEntity.builder().id(id).plate("ABC123").build();
        when(finder.execute(id,user.getPrefecture().getId())).thenReturn(target);
        
        when(repository.save(any(VehicleFilesEntity.class))).thenAnswer(i -> {
            VehicleFilesEntity saved = i.getArgument(0); saved.setId(UUID.randomUUID()); return saved;
        });
        when(mapper.map(any(VehicleFilesEntity.class))).thenAnswer(i -> {
            VehicleFilesEntity saved = i.getArgument(0);
            return new FileResponse(saved.getId(),saved.getOriginalFilename(),"https://example.com/photo",saved.getFileCategory(),null);
        });
        var result = useCase.execute(id,file,user);
        var captor = ArgumentCaptor.forClass(VehicleFilesEntity.class);
        verify(repository).save(captor.capture());
        var saved = captor.getValue();
        assertSame(target,saved.getVehicle());
        assertSame(user,saved.getFile().getCreator());
        assertEquals(file.getOriginalFilename(),saved.getOriginalFilename());
        assertEquals(file.getContentType(),saved.getFile().getMimeType());
        assertEquals(file.getSize(),saved.getFile().getFileSizeBytes().longValue());
        assertEquals(FileCategory.VEHICLE_PHOTO,saved.getFileCategory());
        assertEquals(saved.getId(),result.id());
        assertEquals(file.getOriginalFilename(),result.originalFilename());
        assertEquals(FileCategory.VEHICLE_PHOTO,result.fileCategory());
        assertEquals("https://example.com/photo",result.url());
        verify(storage).upload(file,saved.getObjectKey());
        verify(mapper).map(saved);
        verify(validator).execute(file);
    }
    @Test void doesNotUploadWhenLookupFails() {
        var user = user(); var file = photo(); var id = UUID.randomUUID();
        var failure = new IllegalStateException("not found");
        when(finder.execute(id,user.getPrefecture().getId())).thenThrow(failure);
        assertSame(failure,assertThrows(IllegalStateException.class,()->useCase.execute(id,file,user)));
        verifyNoInteractions(repository,storage,mapper);
    }
}
