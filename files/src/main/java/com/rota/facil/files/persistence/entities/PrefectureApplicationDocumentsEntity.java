package com.rota.facil.files.persistence.entities;

import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.prefectures.persistence.entitites.PrefectureApplicationEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Table(name = "prefecture_application_documents_tb")
@Entity
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class PrefectureApplicationDocumentsEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "document_id")
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "application_id")
    private PrefectureApplicationEntity prefectureApplication;

    @Column(name = "original_filename")
    private String originalFilename;

    @Column(name = "object_key")
    private String objectKey;

    @Column(name = "mime_type")
    private String mimeType;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "file_category")
    private FileCategory fileCategory = FileCategory.PREFECTURE_APPLICATION_DOCUMENT;

    @Builder.Default
    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public void generateObjectKey() {
        this.objectKey = this.fileCategory + "/" + this.prefectureApplication.getName() + "_"  + this.prefectureApplication.getIbgeCode() + "/" + this.originalFilename;
    }
}
