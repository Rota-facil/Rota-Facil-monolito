package com.rota.facil.files.persistence.entities;

import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Builder
@Table(name = "board_points_files_tb")
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BoardPointFilesEntity implements FileComposition {
    @Id
    @Column(name = "file_id")
    private UUID id;

    @MapsId
    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "file_id")
    private FileEntity file;

    @ManyToOne
    @JoinColumn(name = "board_point_id")
    private BoardPointEntity boardPoint;

    public static BoardPointFilesEntity newFile(
            UserEntity creator, PrefectureEntity prefecture,
            String originalFilename, String mimeType, long fileSizeBytes,
            FileCategory fileCategory, BoardPointEntity boardPoint
    ) {
        FileEntity file = FileEntity.newFile(
                creator, prefecture, originalFilename, mimeType, fileSizeBytes, fileCategory
        );
        BoardPointFilesEntity created = BoardPointFilesEntity.builder()
                .file(file)
                .boardPoint(boardPoint)
                .build();
        created.generateObjectKey();
        return created;
    }

    public String generateObjectKey() {
        this.file.setObjectKey(
                this.file.getFileCategory().name().toLowerCase() + "/"
                        + this.file.getPrefecture().getName() + "_" + this.file.getPrefecture().getId() + "/"
                        + this.boardPoint.getName() + "_" + this.boardPoint.getId() + "/"
                        + this.file.getOriginalFilename() + "_" + UUID.randomUUID()
        );
        return this.file.getObjectKey();
    }
}
