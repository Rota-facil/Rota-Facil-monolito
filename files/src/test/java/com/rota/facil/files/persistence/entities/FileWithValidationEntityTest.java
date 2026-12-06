package com.rota.facil.files.persistence.entities;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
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

class FileWithValidationEntityTest {
    @Test void shouldStartInAnalysis() {
        var user = UploadFileFixture.user();
        var file = FileWithValidationEntity.newFile(user, user.getPrefecture(), "cnh.pdf", "application/pdf", 12L, FileCategory.CNH);
        assertTrue(file.isAnalysis());
        assertFalse(file.isApproved());
        assertFalse(file.isReject());
        assertEquals("cnh.pdf", file.getOriginalFilename());
    }
    @Test void shouldResetValidationOnUpdate() {
        var user = UploadFileFixture.user();
        var file = FileWithValidationEntity.newFile(user, user.getPrefecture(), "cnh.pdf", "application/pdf", 12L, FileCategory.CNH);
        file.setValidationStatus(FileValidationStatus.APPROVED);
        assertTrue(file.isApproved());
        file.update("new.pdf", "application/pdf", 25L);
        assertTrue(file.isAnalysis());
        assertFalse(file.isApproved());
        assertEquals("new.pdf", file.getOriginalFilename());
        assertEquals(25L, file.getFileSizeBytes());
    }
}
