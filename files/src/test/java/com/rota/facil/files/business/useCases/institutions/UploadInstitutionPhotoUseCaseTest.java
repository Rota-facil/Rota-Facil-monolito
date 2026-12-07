package com.rota.facil.files.business.useCases.institutions;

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

import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import com.rota.facil.places.business.helpers.institutions.FindInstitutionByIdHelper;
@ExtendWith(MockitoExtension.class)
class UploadInstitutionPhotoUseCaseTest {
    @Mock FindInstitutionByIdHelper finder;
    @Mock ValidateImageHelper validator;
    @Mock FindFileByIdHelper findFile;
    @Mock InstitutionFilesRepository repository;
    @Mock FileStorage storage;
    @Mock FileMapper mapper;
    @InjectMocks UploadInstitutionPhotoUseCase useCase;
    @Test void uploadsAndMapsPersistedFile() {
        var user = user(); var file = photo(); var id = UUID.randomUUID();
        var target = InstitutionEntity.builder().id(id).name("ABC123").build();
        when(finder.execute(id,user.getPrefecture().getId())).thenReturn(target);
        when(repository.findByInstitutionIdAndPrefectureIdAndFileCategory(id,user.getPrefecture().getId(),FileCategory.INSTITUTION_PHOTO)).thenReturn(Optional.empty());
        when(repository.save(any(InstitutionFilesEntity.class))).thenAnswer(i -> {
            InstitutionFilesEntity saved = i.getArgument(0); saved.setId(UUID.randomUUID()); return saved;
        });
        when(mapper.map(any(InstitutionFilesEntity.class))).thenAnswer(i -> {
            InstitutionFilesEntity saved = i.getArgument(0);
            return new FileResponse(saved.getId(),saved.getOriginalFilename(),"https://example.com/photo",saved.getFileCategory(),null);
        });
        var result = useCase.execute(id,file,user);
        var captor = ArgumentCaptor.forClass(InstitutionFilesEntity.class);
        verify(repository).save(captor.capture());
        var saved = captor.getValue();
        assertSame(target,saved.getInstitution());
        assertSame(user,saved.getFile().getCreator());
        assertEquals(file.getOriginalFilename(),saved.getOriginalFilename());
        assertEquals(file.getContentType(),saved.getFile().getMimeType());
        assertEquals(file.getSize(),saved.getFile().getFileSizeBytes().longValue());
        assertEquals(FileCategory.INSTITUTION_PHOTO,saved.getFileCategory());
        assertEquals(saved.getId(),result.id());
        assertEquals(file.getOriginalFilename(),result.originalFilename());
        assertEquals(FileCategory.INSTITUTION_PHOTO,result.fileCategory());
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
