package com.rota.facil.files.business.useCases.vehicles;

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
import com.rota.facil.files.business.helpers.FindFileByIdHelper;
import com.rota.facil.files.business.helpers.FindVehiclePhotoByIdHelper;
import com.rota.facil.vehicles.business.helpers.FindVehicleByIdHelper;

@ExtendWith(MockitoExtension.class)
class UpdateVehiclePhotoUseCaseTest {
    @Mock FindVehicleByIdHelper findVehicleByIdHelper;
    @Mock FindFileByIdHelper findFileByIdHelper;
    @Mock FindVehiclePhotoByIdHelper findVehiclePhotoByIdHelper;
    @Mock ValidateImageHelper validateImageHelper;
    @Mock VehicleFilesRepository vehicleFilesRepository;
    @Mock FileStorage fileStorage;
    @Mock FileMapper fileMapper;
    @InjectMocks UpdateVehiclePhotoUseCase useCase;

    @Test
    void shouldUpdatePhotoSuccessfully() {
        var user = UploadFileFixture.user();
        var ownerId = UUID.randomUUID();
        var photoId = UUID.randomUUID();
        var prefectureId = user.getPrefecture().getId();
        var file = FileEntity.builder().id(photoId).originalFilename("old.png").objectKey("photos/old.png").fileCategory(FileCategory.VEHICLE_PHOTO).createdAt(LocalDateTime.of(2026,1,1,12,0)).build();
        var photo = VehicleFilesEntity.builder().id(photoId).file(file).build();
        var upload = UploadFileFixture.photo();
        when(findVehiclePhotoByIdHelper.execute(photoId, ownerId, prefectureId)).thenReturn(photo);
        when(vehicleFilesRepository.save(photo)).thenReturn(photo);
        var response = new FileResponse(photoId, upload.getOriginalFilename(), "https://example.com/photo", FileCategory.VEHICLE_PHOTO, file.getCreatedAt());
        when(fileMapper.map(photo)).thenReturn(response);
        var result = useCase.execute(ownerId, photoId, upload, user);
        assertEquals(upload.getOriginalFilename(), file.getOriginalFilename());
        assertEquals(upload.getContentType(), file.getMimeType());
        assertEquals(upload.getSize(), file.getFileSizeBytes().longValue());
        assertEquals(photoId, result.id());
        assertEquals(file.getOriginalFilename(), result.originalFilename());
        assertEquals(file.getFileCategory(), result.fileCategory());
        assertEquals(file.getCreatedAt(), result.createdAt());
        assertEquals(response.url(), result.url());
        verify(fileMapper).map(photo);
        verify(validateImageHelper).execute(upload);
        verify(findVehiclePhotoByIdHelper).execute(photoId, ownerId, prefectureId);
        verify(fileStorage).delete("photos/old.png");
        verify(fileStorage).upload(upload, "photos/old.png");
        verify(vehicleFilesRepository).save(photo);
    }

    @Test
    void shouldPropagateFileNotFound() {
        var user = UploadFileFixture.user();
        var ownerId = UUID.randomUUID();
        var photoId = UUID.randomUUID();
        var prefectureId = user.getPrefecture().getId();
        var upload = UploadFileFixture.photo();
        when(findVehiclePhotoByIdHelper.execute(photoId, ownerId, prefectureId)).thenThrow(new FileNotFoundException());
        assertThrows(FileNotFoundException.class, () -> useCase.execute(ownerId, photoId, upload, user));
        verify(validateImageHelper).execute(upload);
        verify(findVehiclePhotoByIdHelper).execute(photoId, ownerId, prefectureId);
        verifyNoInteractions(fileStorage, vehicleFilesRepository, fileMapper);
    }
}
