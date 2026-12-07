package com.rota.facil.reports.http.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReportDocumentTest {
    @Test void shouldExposeDocumentContentAndFilename() {
        byte[] content = {1, 2};
        var document = new ReportDocument(content, "report.pdf");
        assertArrayEquals(content, document.content());
        assertEquals("report.pdf", document.filename());
    }
}
