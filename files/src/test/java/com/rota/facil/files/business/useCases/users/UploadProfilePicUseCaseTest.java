package com.rota.facil.files.business.useCases.users;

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
class UploadProfilePicUseCaseTest {
    @Mock UploadProfilePicHelper helper;
    @Mock FileMapper mapper;
    @InjectMocks UploadProfilePicUseCase useCase;
    @Test void returnsMappedProfilePicture() {
        var user = user(); var file = photo();
        var saved = FileEntity.newFile(user,user.getPrefecture(),file.getOriginalFilename(),file.getContentType(),file.getSize(),FileCategory.PROFILE_PIC);
        saved.setId(UUID.randomUUID());
        var response = new FileResponse(saved.getId(),saved.getOriginalFilename(),"https://example.com/photo",saved.getFileCategory(),null);
        when(helper.execute(user,file)).thenReturn(saved);
        when(mapper.map(saved)).thenReturn(response);
        var result = useCase.execute(user,file);
        assertEquals(saved.getId(),result.id());
        assertEquals(file.getOriginalFilename(),result.originalFilename());
        assertEquals(FileCategory.PROFILE_PIC,result.fileCategory());
        assertEquals(response.url(),result.url());
        verify(helper).execute(user,file); verify(mapper).map(saved);
    }
    @Test void propagatesUploadFailureWithoutMapping() {
        var user = user(); var file = photo();
        var failure = new IllegalStateException("upload failed");
        when(helper.execute(user,file)).thenThrow(failure);
        assertSame(failure,assertThrows(IllegalStateException.class,()->useCase.execute(user,file)));
        verifyNoInteractions(mapper);
    }
}
