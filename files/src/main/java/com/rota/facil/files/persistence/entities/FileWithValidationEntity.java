package com.rota.facil.files.persistence.entities;

import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.files.domain.enums.FileValidationStatus;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Builder
@Table(name = "files_with_validation_tb")
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FileWithValidationEntity implements FileComposition {
    @Id
    @Column(name = "file_id")
    private UUID id;

    @MapsId
    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "file_id")
    private FileEntity file;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "validation_status")
    private FileValidationStatus validationStatus = FileValidationStatus.ANALYSIS;

    public boolean isApproved() {
        return this.validationStatus.equals(FileValidationStatus.APPROVED);
    }

    public boolean isAnalysis() {
        return this.validationStatus.equals(FileValidationStatus.ANALYSIS);
    }

    public boolean isReject() {
        return this.validationStatus.equals(FileValidationStatus.REJECTED);
    }

    public String generateObjectKey() {
        return this.file.generateObjectKey();
    }

    @Override
    public void update(String originalFilename, String mimeType, long fileSizeBytes) {
        this.file.update(originalFilename, mimeType, fileSizeBytes);
        this.validationStatus = FileValidationStatus.ANALYSIS;
    }

    public static FileWithValidationEntity newFile(
            UserEntity creator, PrefectureEntity prefecture,
            String originalFilename, String mimeType, long fileSizeBytes,
            FileCategory fileCategory
    ) {
        FileEntity file = FileEntity.newFile(
                creator, prefecture, originalFilename, mimeType, fileSizeBytes, fileCategory
        );
        return FileWithValidationEntity.builder()
                .file(file)
                .validationStatus(FileValidationStatus.ANALYSIS)
                .build();
    }
}
