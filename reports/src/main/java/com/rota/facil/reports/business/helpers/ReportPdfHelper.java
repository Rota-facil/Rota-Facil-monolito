package com.rota.facil.reports.business.helpers;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.text.Normalizer;

@Component
public class ReportPdfHelper {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final float LEFT = 42;
    private static final float TOP = 770;
    private static final float BOTTOM = 45;

    public byte[] create(String title, LocalDate start, LocalDate end, List<String> rows) {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDPageContentStream stream = new PDPageContentStream(document, page);
            float y = writeHeader(stream, title, start, end);
            for (String row : rows) {
                if (y < BOTTOM) {
                    stream.close();
                    page = new PDPage(PDRectangle.A4);
                    document.addPage(page);
                    stream = new PDPageContentStream(document, page);
                    y = writeHeader(stream, title, start, end);
                }
                stream.beginText();
                stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 9);
                stream.newLineAtOffset(LEFT, y);
                stream.showText(safe(row));
                stream.endText();
                y -= 15;
            }
            if (rows.isEmpty()) {
                stream.beginText();
                stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE), 10);
                stream.newLineAtOffset(LEFT, y);
                stream.showText("Nenhum registro encontrado no período informado.");
                stream.endText();
            }
            stream.close();
            document.save(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Não foi possível gerar o relatório em PDF", exception);
        }
    }

    private float writeHeader(PDPageContentStream stream, String title, LocalDate start, LocalDate end) throws IOException {
        stream.beginText();
        stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 16);
        stream.newLineAtOffset(LEFT, TOP);
        stream.showText(safe(title));
        stream.newLineAtOffset(0, -22);
        stream.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
        stream.showText("Período: " + DATE.format(start) + " a " + DATE.format(end));
        stream.endText();
        return TOP - 58;
    }

    private String safe(String value) {
        if (value == null) return "-";
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("[^\\p{ASCII}]", "").replaceAll("[^\\x20-\\x7E]", " ");
    }
}
