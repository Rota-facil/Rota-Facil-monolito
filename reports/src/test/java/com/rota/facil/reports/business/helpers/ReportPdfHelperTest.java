package com.rota.facil.reports.business.helpers;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
class ReportPdfHelperTest {
    private final ReportPdfHelper helper = new ReportPdfHelper();
    private final LocalDate start = LocalDate.of(2026, 11, 1);
    private final LocalDate end = start.plusDays(2);
    @Test void shouldGenerateReadablePdfWithNormalizedText() throws Exception {
        byte[] bytes = helper.create("Presença diária", start, end, List.of("João - Presente"));
        try (var document = Loader.loadPDF(bytes)) {
            assertEquals(1, document.getNumberOfPages());
            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains("Presenca diaria"));
            assertTrue(text.contains("01/11/2026 a 03/11/2026"));
            assertTrue(text.contains("Joao - Presente"));
        }
    }
    @Test void shouldIncludeEmptyReportMessage() throws Exception {
        try (var document = Loader.loadPDF(helper.create("Relatorio", start, end, List.of()))) {
            assertEquals(1, document.getNumberOfPages());
            assertTrue(new PDFTextStripper().getText(document).contains("Nenhum registro encontrado no período informado."));
        }
    }
    @Test void shouldPaginateAndPreserveAllRows() throws Exception {
        var rows = IntStream.rangeClosed(1, 100).mapToObj(i -> String.format("Registro %03d", i)).toList();
        try (var document = Loader.loadPDF(helper.create("Relatorio", start, end, rows))) {
            assertTrue(document.getNumberOfPages() > 1);
            String text = new PDFTextStripper().getText(document);
            for (String row : rows) assertTrue(text.contains(row), row);
            var stripper = new PDFTextStripper();
            stripper.setStartPage(2);
            stripper.setEndPage(2);
            assertTrue(stripper.getText(document).contains("Relatorio"));
        }
    }
}
