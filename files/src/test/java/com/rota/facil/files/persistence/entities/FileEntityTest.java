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

class FileEntityTest {
    @Test void shouldGenerateProfileKey() {
        var user = UploadFileFixture.user();
        var file = FileEntity.newFile(user, user.getPrefecture(), "foto.png", "image/png", 12L, FileCategory.PROFILE_PIC);
        assertEquals(user, file.getCreator());
        assertEquals(12L, file.getFileSizeBytes());
        assertTrue(file.getObjectKey().startsWith("profile_pic/" + user.getPrefecture().getName() + "_" + user.getPrefecture().getId() + "/" + user.getEmail() + "_" + user.getId() + "/foto.png_"));
    }
    @Test void shouldUpdateMetadataWithoutChangingKey() {
        var user = UploadFileFixture.user();
        var file = FileEntity.newFile(user, user.getPrefecture(), "old.pdf", "application/pdf", 12L, FileCategory.GENERIC_FILE);
        var key = file.getObjectKey();
        file.update("new.png", "image/png", 30L);
        assertEquals("new.png", file.getOriginalFilename());
        assertEquals("image/png", file.getMimeType());
        assertEquals(30L, file.getFileSizeBytes());
        assertEquals(key, file.getObjectKey());
    }
    @Test void shouldGenerateGenericKeyWithoutCreator() {
        var prefecture = UploadFileFixture.user().getPrefecture();
        var file = FileEntity.newFile(null, prefecture, "document.pdf", "application/pdf", 42L, FileCategory.GENERIC_FILE);
        assertNull(file.getCreator());
        assertEquals(prefecture, file.getPrefecture());
        assertEquals(FileCategory.GENERIC_FILE, file.getFileCategory());
        assertEquals("document.pdf", file.getOriginalFilename());
        assertEquals("application/pdf", file.getMimeType());
        assertEquals(42L, file.getFileSizeBytes());
        assertTrue(file.getObjectKey().startsWith("generic_file/" + prefecture.getName() + "_" + prefecture.getId() + "/document.pdf_"));
    }
}
