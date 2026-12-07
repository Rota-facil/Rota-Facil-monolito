package com.rota.facil.reports.business.helpers;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
class BytesMultipartFileTest {
    @Test void shouldExposeFileMetadataAndContent() throws Exception {
        byte[] content = {1, 2, 3};
        var file = new BytesMultipartFile("report.pdf", content);
        assertEquals("report.pdf", file.getName());
        assertEquals("report.pdf", file.getOriginalFilename());
        assertEquals("application/pdf", file.getContentType());
        assertEquals(3L, file.getSize());
        assertFalse(file.isEmpty());
        assertArrayEquals(content, file.getBytes());
        try (var stream = file.getInputStream()) { assertArrayEquals(content, stream.readAllBytes()); }
    }
    @Test void shouldIdentifyEmptyFile() {
        var file = new BytesMultipartFile("empty.pdf", new byte[0]);
        assertTrue(file.isEmpty());
        assertEquals(0L, file.getSize());
    }
    @Test void shouldTransferContent(@TempDir Path directory) throws Exception {
        byte[] content = {4, 5};
        var destination = directory.resolve("report.pdf");
        new BytesMultipartFile("report.pdf", content).transferTo(destination.toFile());
        assertArrayEquals(content, Files.readAllBytes(destination));
    }
}
