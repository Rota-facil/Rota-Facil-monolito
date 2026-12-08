package com.rota.facil.reports.business.helpers;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.files.persistence.entities.FileEntity;
import com.rota.facil.files.persistence.repositories.FileRepository;
import com.rota.facil.files.storage.FileStorage;
import com.rota.facil.reports.fixture.ReportFixture;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.web.multipart.MultipartFile;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class GeneratedReportFileHelperTest {
    @Mock FileRepository repository;
    @Mock FileStorage storage;
    @InjectMocks GeneratedReportFileHelper helper;
    @Test void shouldStoreReportAndMetadata() throws Exception {
        var user = ReportFixture.user();
        user.getPrefecture().setName("São José");
        byte[] content = {1, 2, 3};
        var category = FileCategory.REPORT_DAILY_PRESENCE;
        var result = helper.store(content, "Presença Diária", category, user);
        assertArrayEquals(content, result.content());
        assertTrue(result.filename().matches("presenca-diaria_[0-9]{8}_[0-9]{6}\\.pdf"));
        String key = "relatorio/sao-jose/presenca-diaria/" + result.filename();
        var file = ArgumentCaptor.forClass(MultipartFile.class);
        var entity = ArgumentCaptor.forClass(FileEntity.class);
        var order = inOrder(storage, repository);
        order.verify(storage).upload(file.capture(), eq(key));
        order.verify(repository).save(entity.capture());
        assertEquals(result.filename(), file.getValue().getOriginalFilename());
        assertArrayEquals(content, file.getValue().getBytes());
        var saved = entity.getValue();
        assertEquals(key, saved.getObjectKey());
        assertEquals(result.filename(), saved.getOriginalFilename());
        assertSame(user, saved.getCreator());
        assertSame(user.getPrefecture(), saved.getPrefecture());
        assertEquals(category, saved.getFileCategory());
        assertEquals("application/pdf", saved.getMimeType());
        assertEquals(3L, saved.getFileSizeBytes().longValue());
    }
    @Test void shouldNotPersistWhenUploadFails() {
        var user = ReportFixture.user();
        user.getPrefecture().setName("Cidade");
        var failure = new IllegalStateException("upload failed");
        doThrow(failure).when(storage).upload(any(MultipartFile.class), anyString());
        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> helper.store(new byte[]{1}, "Relatorio", FileCategory.REPORT_CANCELLED_TRIPS, user)));
        verifyNoInteractions(repository);
    }
}
