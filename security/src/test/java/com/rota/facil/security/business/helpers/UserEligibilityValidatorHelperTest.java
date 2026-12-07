package com.rota.facil.security.business.helpers;

import com.rota.facil.security.fixture.*;
import com.rota.facil.security.http.exceptions.*;
import com.rota.facil.security.persistence.entities.UserTokenEntity;
import com.rota.facil.security.persistence.repositories.UserTokenRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.rota.facil.files.persistence.repositories.FileWithValidationRepository;
import com.rota.facil.files.domain.enums.FileValidationStatus;
import com.rota.facil.files.http.exceptions.FileNotFoundException;
import com.rota.facil.users.domain.Role;

@ExtendWith(MockitoExtension.class)
class UserEligibilityValidatorHelperTest {
    @Mock private FileWithValidationRepository repository;
    @InjectMocks private UserEligibilityValidatorHelper helper;
    @Test
    @DisplayName("Deve validar STUDENT com documento APPROVED")
    void shouldValidateStudentApproved() {
        UserEntity user = HelperFixture.user(Role.STUDENT);
        when(repository.findEnrollmentCertificateByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId())).thenReturn(Optional.of(HelperFixture.document(FileValidationStatus.APPROVED)));
        assertDoesNotThrow(() -> helper.execute(user));
        verify(repository).findEnrollmentCertificateByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId());
        verifyNoMoreInteractions(repository);
    }
    @Test
    @DisplayName("Deve validar STUDENT com documento ANALYSIS")
    void shouldValidateStudentAnalysis() {
        UserEntity user = HelperFixture.user(Role.STUDENT);
        when(repository.findEnrollmentCertificateByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId())).thenReturn(Optional.of(HelperFixture.document(FileValidationStatus.ANALYSIS)));
        assertThrows(UserDocumentationAnalysisException.class, () -> helper.execute(user));
        verify(repository).findEnrollmentCertificateByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId());
        verifyNoMoreInteractions(repository);
    }
    @Test
    @DisplayName("Deve validar STUDENT com documento REJECTED")
    void shouldValidateStudentRejected() {
        UserEntity user = HelperFixture.user(Role.STUDENT);
        when(repository.findEnrollmentCertificateByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId())).thenReturn(Optional.of(HelperFixture.document(FileValidationStatus.REJECTED)));
        assertThrows(UserDocumentationRejectException.class, () -> helper.execute(user));
        verify(repository).findEnrollmentCertificateByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId());
        verifyNoMoreInteractions(repository);
    }
    @Test
    @DisplayName("Deve validar STUDENT com documento MISSING")
    void shouldValidateStudentMissing() {
        UserEntity user = HelperFixture.user(Role.STUDENT);
        when(repository.findEnrollmentCertificateByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId())).thenReturn(Optional.empty());
        assertThrows(FileNotFoundException.class, () -> helper.execute(user));
        verify(repository).findEnrollmentCertificateByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId());
        verifyNoMoreInteractions(repository);
    }
    @Test
    @DisplayName("Deve validar DRIVER com documento APPROVED")
    void shouldValidateDriverApproved() {
        UserEntity user = HelperFixture.user(Role.DRIVER);
        when(repository.findCNHByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId())).thenReturn(Optional.of(HelperFixture.document(FileValidationStatus.APPROVED)));
        assertDoesNotThrow(() -> helper.execute(user));
        verify(repository).findCNHByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId());
        verifyNoMoreInteractions(repository);
    }
    @Test
    @DisplayName("Deve validar DRIVER com documento ANALYSIS")
    void shouldValidateDriverAnalysis() {
        UserEntity user = HelperFixture.user(Role.DRIVER);
        when(repository.findCNHByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId())).thenReturn(Optional.of(HelperFixture.document(FileValidationStatus.ANALYSIS)));
        assertThrows(UserDocumentationAnalysisException.class, () -> helper.execute(user));
        verify(repository).findCNHByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId());
        verifyNoMoreInteractions(repository);
    }
    @Test
    @DisplayName("Deve validar DRIVER com documento REJECTED")
    void shouldValidateDriverRejected() {
        UserEntity user = HelperFixture.user(Role.DRIVER);
        when(repository.findCNHByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId())).thenReturn(Optional.of(HelperFixture.document(FileValidationStatus.REJECTED)));
        assertThrows(UserDocumentationRejectException.class, () -> helper.execute(user));
        verify(repository).findCNHByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId());
        verifyNoMoreInteractions(repository);
    }
    @Test
    @DisplayName("Deve validar DRIVER com documento MISSING")
    void shouldValidateDriverMissing() {
        UserEntity user = HelperFixture.user(Role.DRIVER);
        when(repository.findCNHByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId())).thenReturn(Optional.empty());
        assertThrows(FileNotFoundException.class, () -> helper.execute(user));
        verify(repository).findCNHByUserIdAndPrefectureId(user.getId(), user.getPrefecture().getId());
        verifyNoMoreInteractions(repository);
    }
    @Test
    @DisplayName("Deve permitir administrador sem consultar documentos")
    void shouldAllowAdmin() {
        assertDoesNotThrow(() -> helper.execute(HelperFixture.user(Role.ADMIN)));
        verifyNoInteractions(repository);
    }
}
