package com.rota.facil.files.business.useCases;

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

@ExtendWith(MockitoExtension.class)
class GenericUploadFileUseCaseTest {
    @Mock FileRepository repository;
    @Mock FileStorage storage;
    @InjectMocks GenericUploadFileUseCase useCase;
    @Test void uploadsAndPersistsMetadata() {
        var user = user(); var file = photo();
        when(repository.save(any(FileEntity.class))).thenAnswer(i -> i.getArgument(0));
        var result = useCase.execute(file,user);
        assertEquals(file.getOriginalFilename(),result.getOriginalFilename());
        assertEquals(file.getContentType(),result.getMimeType());
        assertEquals(file.getSize(),result.getFileSizeBytes().longValue());
        assertEquals(FileCategory.GENERIC_FILE,result.getFileCategory());
        assertSame(user,result.getCreator());
        assertSame(user.getPrefecture(),result.getPrefecture());
        assertTrue(result.getObjectKey().startsWith("generic_file/"));
        var order = inOrder(storage,repository);
        order.verify(storage).upload(file,result.getObjectKey());
        order.verify(repository).save(result);
    }
    @Test void doesNotPersistWhenStorageFails() {
        var user = user(); var file = photo();
        var failure = new IllegalStateException("storage unavailable");
        doThrow(failure).when(storage).upload(eq(file),anyString());
        assertSame(failure,assertThrows(IllegalStateException.class,()->useCase.execute(file,user)));
        verifyNoInteractions(repository);
    }
}
