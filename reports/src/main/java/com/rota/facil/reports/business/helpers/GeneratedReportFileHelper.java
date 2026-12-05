package com.rota.facil.reports.business.helpers;

import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.files.persistence.entities.FileEntity;
import com.rota.facil.files.persistence.repositories.FileRepository;
import com.rota.facil.files.storage.FileStorage;
import com.rota.facil.reports.http.dto.ReportDocument;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.text.Normalizer;

@Component
@RequiredArgsConstructor
public class GeneratedReportFileHelper {
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final FileRepository fileRepository;
    private final FileStorage fileStorage;

    public ReportDocument store(byte[] content, String reportName, FileCategory category, UserEntity user) {
        String filename = slug(reportName) + "_" + LocalDateTime.now().format(TIMESTAMP) + ".pdf";
        String objectKey = "relatorio/" + slug(user.getPrefecture().getName()) + "/" + slug(reportName)
                + "/" + filename;

        fileStorage.upload(new BytesMultipartFile(filename, content), objectKey);
        fileRepository.save(FileEntity.builder()
                .originalFilename(filename)
                .objectKey(objectKey)
                .creator(user)
                .prefecture(user.getPrefecture())
                .fileCategory(category)
                .mimeType("application/pdf")
                .fileSizeBytes((long) content.length)
                .build());
        return new ReportDocument(content, filename);
    }

    private String slug(String value) {
        String normalized = Normalizer.normalize(value == null ? "relatorio" : value, Normalizer.Form.NFD)
                .replaceAll("[^\\p{ASCII}]", "").toLowerCase();
        return normalized.replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }
}
