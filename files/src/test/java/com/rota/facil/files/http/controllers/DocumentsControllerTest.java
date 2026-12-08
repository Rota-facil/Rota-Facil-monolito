package com.rota.facil.files.http.controllers;

import com.rota.facil.files.business.useCases.users.admins.EvaluateDocumentUseCase;
import com.rota.facil.files.business.useCases.users.admins.FetchEnrollmentCertificateOfUserUseCase;
import com.rota.facil.files.business.useCases.users.admins.FetchCNHOfUserUseCase;
import com.rota.facil.files.business.useCases.users.admins.UploadCnhForDriverUseCase;
import com.rota.facil.files.business.useCases.users.drivers.FetchMyCNHUseCase;
import com.rota.facil.files.business.useCases.users.drivers.UploadCnhUseCase;
import com.rota.facil.files.business.useCases.users.students.FetchMyEnrollmentCertificateUseCase;
import com.rota.facil.files.business.useCases.users.students.UploadEnrollmentCertificateUseCase;
import com.rota.facil.files.domain.enums.FileValidationStatus;
import com.rota.facil.files.http.dto.response.FileWithValidationResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.files.fixture.UploadFileFixture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentsControllerTest {
    @Mock private UploadEnrollmentCertificateUseCase uploadEnrollmentCertificateUseCase;
    @Mock private UploadCnhUseCase uploadCnhUseCase;
    @Mock private EvaluateDocumentUseCase evaluateDocumentUseCase;
    @Mock private FetchMyEnrollmentCertificateUseCase fetchMyEnrollmentCertificateUseCase;
    @Mock private FetchMyCNHUseCase fetchMyCNHUseCase;
    @Mock private FetchEnrollmentCertificateOfUserUseCase fetchEnrollmentCertificateOfUserUseCase;
    @Mock private FetchCNHOfUserUseCase fetchCNHOfUserUseCase;
    @Mock private UploadCnhForDriverUseCase uploadCnhForDriverUseCase;

    @InjectMocks private DocumentsController controller;

    private static FileWithValidationResponse document(FileCategory category) {
        return new FileWithValidationResponse(UUID.randomUUID(), "document.pdf", "https://example.com/document.pdf", category, FileValidationStatus.ANALYSIS, LocalDateTime.of(2026, 1, 1, 12, 0));
    }

    @Test void shouldUploadEnrollmentCertificate() {
        var user = UploadFileFixture.user();
        var file = new MockMultipartFile("file", "document.pdf", "application/pdf", new byte[]{1, 2});
        var expected = document(FileCategory.ENROLLMENT_CERTIFICATE);
        when(uploadEnrollmentCertificateUseCase.execute(user, file)).thenReturn(expected);
        var response = controller.uploadEnrollmentCertificate(user, file);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(uploadEnrollmentCertificateUseCase).execute(user, file);
    }

    @Test void shouldFetchMyEnrollmentCertificate() {
        var user = UploadFileFixture.user();
        var expected = document(FileCategory.ENROLLMENT_CERTIFICATE);
        when(fetchMyEnrollmentCertificateUseCase.execute(user)).thenReturn(expected);
        var response = controller.fetchMyEnrollmentCertificate(user);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(fetchMyEnrollmentCertificateUseCase).execute(user);
    }

    @Test void shouldFetchEnrollmentCertificateOfUser() {
        var user = UploadFileFixture.user();
        var id = UUID.randomUUID();
        var expected = document(FileCategory.ENROLLMENT_CERTIFICATE);
        when(fetchEnrollmentCertificateOfUserUseCase.execute(user, id)).thenReturn(expected);
        var response = controller.fetchEnrollmentCertificateOfUser(user, id);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(fetchEnrollmentCertificateOfUserUseCase).execute(user, id);
    }

    @Test void shouldUploadCnh() {
        var user = UploadFileFixture.user();
        var file = new MockMultipartFile("file", "document.pdf", "application/pdf", new byte[]{1, 2});
        var expected = document(FileCategory.CNH);
        when(uploadCnhUseCase.execute(user, file)).thenReturn(expected);
        var response = controller.uploadCnh(user, file);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(uploadCnhUseCase).execute(user, file);
    }

    @Test void shouldUploadCnhForDriver() {
        var user = UploadFileFixture.user();
        var id = UUID.randomUUID();
        var file = new MockMultipartFile("file", "document.pdf", "application/pdf", new byte[]{1, 2});
        var expected = document(FileCategory.CNH);
        when(uploadCnhForDriverUseCase.execute(user, id, file)).thenReturn(expected);
        var response = controller.uploadCnhForDriver(user, id, file);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(uploadCnhForDriverUseCase).execute(user, id, file);
    }

    @Test void shouldFetchMyCNH() {
        var user = UploadFileFixture.user();
        var expected = document(FileCategory.CNH);
        when(fetchMyCNHUseCase.execute(user)).thenReturn(expected);
        var response = controller.fetchMyCNH(user);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(fetchMyCNHUseCase).execute(user);
    }

    @Test void shouldFetchCNHOfUser() {
        var user = UploadFileFixture.user();
        var id = UUID.randomUUID();
        var expected = document(FileCategory.CNH);
        when(fetchCNHOfUserUseCase.execute(user, id)).thenReturn(expected);
        var response = controller.fetchCNHOfUser(user, id);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(fetchCNHOfUserUseCase).execute(user, id);
    }

    @Test void shouldEvaluateDocument() {
        var user = UploadFileFixture.user();
        var id = UUID.randomUUID();
        var expected = document(FileCategory.CNH);
        expected = new FileWithValidationResponse(expected.id(), expected.originalFilename(), expected.url(), expected.fileCategory(), FileValidationStatus.APPROVED, expected.createdAt());
        when(evaluateDocumentUseCase.execute(id, FileValidationStatus.APPROVED, user)).thenReturn(expected);
        var response = controller.evaluateDocument(id, FileValidationStatus.APPROVED, user);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(evaluateDocumentUseCase).execute(id, FileValidationStatus.APPROVED, user);
    }

    @Test void shouldPropagateUploadFailure() {
        var user = UploadFileFixture.user();
        var file = new MockMultipartFile("file", "document.pdf", "application/pdf", new byte[]{1});
        var failure = new IllegalStateException("upload failed");
        when(uploadCnhUseCase.execute(user, file)).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> controller.uploadCnh(user, file)));
        verify(uploadCnhUseCase).execute(user, file);
    }
}
