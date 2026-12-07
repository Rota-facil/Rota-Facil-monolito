package com.rota.facil.files.business.useCases.users.students;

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
class FetchMyEnrollmentCertificateUseCaseTest {
    @Mock FileWithValidationRepository repository;
    @Mock FileMapper mapper;
    @InjectMocks FetchMyEnrollmentCertificateUseCase useCase;
    @Test void shouldReturnFile() {
        var user = UploadFileFixture.user();
        var file = FileWithValidationEntity.newFile(user, user.getPrefecture(), "arquivo.pdf", "application/pdf", 12L, FileCategory.ENROLLMENT_CERTIFICATE);
        file.setId(UUID.randomUUID());
        var response = new FileWithValidationResponse(file.getId(), file.getOriginalFilename(), "https://example.com/file", FileCategory.ENROLLMENT_CERTIFICATE, FileValidationStatus.ANALYSIS, LocalDateTime.now());
        when(repository.findEnrollmentCertificateByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId())).thenReturn(Optional.of(file));
        when(mapper.map(file)).thenReturn(response);
        var result = useCase.execute(user);
        assertEquals(file.getId(), result.id());
        assertEquals(file.getOriginalFilename(), result.originalFilename());
        assertEquals(response.url(), result.url());
        assertEquals(FileCategory.ENROLLMENT_CERTIFICATE, result.fileCategory());
        verify(repository).findEnrollmentCertificateByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId());
        verify(mapper).map(file);
    }
    @Test void shouldRejectMissingFile() {
        var user = UploadFileFixture.user();
        when(repository.findEnrollmentCertificateByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId())).thenReturn(Optional.empty());
        assertThrows(FileNotFoundException.class, () -> useCase.execute(user));
        verify(repository).findEnrollmentCertificateByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId());
        verifyNoInteractions(mapper);
    }
}
