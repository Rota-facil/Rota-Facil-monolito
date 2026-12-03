package com.rota.facil.files.persistence.entities;

import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Builder
@Table(name = "vehicles_files_tb")
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class VehicleFilesEntity implements FileComposition {
    @Id
    @Column(name = "file_id")
    private UUID id;

    @MapsId
    @OneToOne(fetch = FetchType.EAGER, cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "file_id")
    private FileEntity file;

    @ManyToOne
    @JoinColumn(name = "vehicle_id")
    private VehicleEntity vehicle;

    public static VehicleFilesEntity newFile(
            UserEntity creator, PrefectureEntity prefecture,
            String originalFilename, String mimeType, long fileSizeBytes,
            FileCategory fileCategory, VehicleEntity vehicle
    ) {
        FileEntity file = FileEntity.newFile(
                creator, prefecture, originalFilename, mimeType, fileSizeBytes, fileCategory
        );
        VehicleFilesEntity created = VehicleFilesEntity.builder()
                .file(file)
                .vehicle(vehicle)
                .build();
        created.generateObjectKey();
        return created;
    }

    public String generateObjectKey() {
        this.file.setObjectKey(
                this.file.getFileCategory().name().toLowerCase() + "/"
                        + this.file.getPrefecture().getName() + "_" + this.file.getPrefecture().getId() + "/"
                        + this.vehicle.getPlate() + "_" + this.vehicle.getId() + "/"
                        + this.file.getOriginalFilename() + "_" + UUID.randomUUID()
        );
        return this.file.getObjectKey();
    }
}
