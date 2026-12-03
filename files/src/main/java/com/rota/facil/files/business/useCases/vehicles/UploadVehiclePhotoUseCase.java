package com.rota.facil.files.business.useCases.vehicles;

import com.rota.facil.files.business.helpers.FindFileByIdHelper;
import com.rota.facil.files.business.helpers.ValidateImageHelper;
import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.files.http.dto.response.FileResponse;
import com.rota.facil.files.http.mappers.FileMapper;
import com.rota.facil.files.persistence.entities.FileEntity;
import com.rota.facil.files.persistence.entities.VehicleFilesEntity;
import com.rota.facil.files.persistence.repositories.VehicleFilesRepository;
import com.rota.facil.files.storage.FileStorage;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.helpers.FindVehicleByIdHelper;
import com.rota.facil.vehicles.http.dto.response.vehicles.CreateVehicleResponse;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class UploadVehiclePhotoUseCase {
    private final FindFileByIdHelper findFileByIdHelper;
    private final FindVehicleByIdHelper findVehicleByIdHelper;
    private final ValidateImageHelper validateImageHelper;
    private final VehicleFilesRepository fileRepository;
    private final FileStorage fileStorage;
    private final FileMapper fileMapper;

    @Transactional
    public FileResponse execute(UUID vehicleId, MultipartFile file, UserEntity currentUser) {
        this.validateImageHelper.execute(file);
        VehicleEntity vehicleFound = this.findVehicleByIdHelper.execute(vehicleId, currentUser.getPrefecture().getId());

        VehicleFilesEntity saved = this.fileRepository.save(VehicleFilesEntity.newFile(
                currentUser, currentUser.getPrefecture(),
                file.getOriginalFilename(), file.getContentType(), file.getSize(),
                FileCategory.VEHICLE_PHOTO, vehicleFound
        ));

        this.fileStorage.upload(file, saved.getObjectKey());

        return this.fileMapper.map(saved);
    }

    public void execute(UUID vehiclePhotoId, UUID vehicleId, UserEntity currentUser) {
        FileEntity vehiclePhotoFound = this.findFileByIdHelper.execute(vehiclePhotoId, currentUser.getPrefecture().getId());
        VehicleEntity vehicleFound = this.findVehicleByIdHelper.execute(vehicleId, currentUser.getPrefecture().getId());

        VehicleFilesEntity preSavedVehicleFile = VehicleFilesEntity
                .builder()
                .vehicle(vehicleFound)
                .file(vehiclePhotoFound)
                .build();
        preSavedVehicleFile.setFileCategory(FileCategory.VEHICLE_PHOTO);

        this.fileStorage.moveObject(vehiclePhotoFound.getObjectKey(), preSavedVehicleFile.generateObjectKey());
        this.fileRepository.save(preSavedVehicleFile);
    }
}
