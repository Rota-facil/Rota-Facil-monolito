package com.rota.facil.files.persistence.entities;

import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Builder
@Table(name = "institutions_files_tb")
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InstitutionFilesEntity implements FileComposition {
    @Id
    @Column(name = "file_id")
    private UUID id;

    @MapsId
    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "file_id")
    private FileEntity file;

    @ManyToOne
    @JoinColumn(name = "institution_id")
    private InstitutionEntity institution;

    public static InstitutionFilesEntity newFile(
            UserEntity creator, PrefectureEntity prefecture,
            String originalFilename, String mimeType, long fileSizeBytes,
            FileCategory fileCategory, InstitutionEntity institution
    ) {
        FileEntity file = FileEntity.newFile(
                creator, prefecture, originalFilename, mimeType, fileSizeBytes, fileCategory
        );
        InstitutionFilesEntity created = InstitutionFilesEntity.builder()
                .file(file)
                .institution(institution)
                .build();
        created.generateObjectKey();
        return created;
    }

    public String generateObjectKey() {
        this.file.setObjectKey(
                this.file.getFileCategory().name().toLowerCase() + "/"
                        + this.file.getPrefecture().getName() + "_" + this.file.getPrefecture().getId() + "/"
                        + this.institution.getName() + "_" + this.institution.getId() + "/"
                        + this.file.getOriginalFilename() + "_" + UUID.randomUUID()
        );
        return this.getObjectKey();
    }
}
