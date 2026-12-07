package com.rota.facil.files.business.helpers;
import com.rota.facil.files.persistence.entities.VehicleFilesEntity;
import com.rota.facil.files.persistence.repositories.VehicleFilesRepository;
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
class FindVehiclePhotoByIdHelperTest {
    @Mock private VehicleFilesRepository repository;
    @InjectMocks private FindVehiclePhotoByIdHelper helper;
    @Test void shouldReturnExistingFile() {
        UUID id = UUID.randomUUID(), ownerId = UUID.randomUUID(), prefectureId = UUID.randomUUID();
        VehicleFilesEntity entity = VehicleFilesEntity.builder().id(id).build();
        when(repository.findByIdAndVehicleIdAndPrefectureAndFileCategory(id, ownerId, prefectureId, FileCategory.VEHICLE_PHOTO)).thenReturn(Optional.of(entity));
        var result = helper.execute(id, ownerId, prefectureId);
        assertSame(entity, result);
        assertEquals(id, result.getId());
        verify(repository).findByIdAndVehicleIdAndPrefectureAndFileCategory(id, ownerId, prefectureId, FileCategory.VEHICLE_PHOTO);
    }
    @Test void shouldThrowWhenFileIsMissing() {
        UUID id = UUID.randomUUID(), ownerId = UUID.randomUUID(), prefectureId = UUID.randomUUID();
        when(repository.findByIdAndVehicleIdAndPrefectureAndFileCategory(id, ownerId, prefectureId, FileCategory.VEHICLE_PHOTO)).thenReturn(Optional.empty());
        assertThrows(FileNotFoundException.class, () -> helper.execute(id, ownerId, prefectureId));
        verify(repository).findByIdAndVehicleIdAndPrefectureAndFileCategory(id, ownerId, prefectureId, FileCategory.VEHICLE_PHOTO);
    }
}
