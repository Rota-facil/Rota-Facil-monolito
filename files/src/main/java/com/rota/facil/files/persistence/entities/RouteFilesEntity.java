package com.rota.facil.files.persistence.entities;

import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.journey.persistence.entities.RouteEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Builder
@Table(name = "routes_files_tb")
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RouteFilesEntity implements FileComposition {
    @Id
    @Column(name = "file_id")
    private UUID id;

    @MapsId
    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "file_id")
    private FileEntity file;

    @ManyToOne
    @JoinColumn(name = "route_id")
    private RouteEntity route;

    public static RouteFilesEntity newFile(
            UserEntity creator, PrefectureEntity prefecture,
            String originalFilename, String mimeType, long fileSizeBytes,
            FileCategory fileCategory, RouteEntity route
    ) {
        FileEntity file = FileEntity.newFile(
                creator, prefecture, originalFilename, mimeType, fileSizeBytes, fileCategory
        );
        RouteFilesEntity created = RouteFilesEntity.builder()
                .file(file)
                .route(route)
                .build();
        created.generateObjectKey();
        return created;
    }

    public void generateObjectKey() {
        this.file.setObjectKey(
                this.file.getFileCategory().name().toLowerCase() + "/"
                        + this.file.getPrefecture().getName() + "_" + this.file.getPrefecture().getId() + "/"
                        + this.route.getName() + "_" + this.route.getId() + "/"
                        + this.file.getOriginalFilename() + "_" + UUID.randomUUID()
        );
    }
}
