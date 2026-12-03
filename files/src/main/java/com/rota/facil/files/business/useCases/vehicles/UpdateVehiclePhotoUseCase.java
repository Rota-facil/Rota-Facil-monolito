package com.rota.facil.files.business.useCases.vehicles;

import com.rota.facil.files.business.helpers.FindFileByIdHelper;
import com.rota.facil.files.business.helpers.FindVehiclePhotoByIdHelper;
import com.rota.facil.files.business.helpers.ValidateImageHelper;
import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.files.http.dto.response.FileResponse;
import com.rota.facil.files.http.exceptions.FileNotFoundException;
import com.rota.facil.files.http.mappers.FileMapper;
import com.rota.facil.files.persistence.entities.FileEntity;
import com.rota.facil.files.persistence.entities.VehicleFilesEntity;
import com.rota.facil.files.persistence.repositories.VehicleFilesRepository;
import com.rota.facil.files.storage.FileStorage;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.business.helpers.FindVehicleByIdHelper;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class UpdateVehiclePhotoUseCase {
    private final FindVehicleByIdHelper findVehicleByIdHelper;
    private final FindFileByIdHelper findFileByIdHelper;
    private final FindVehiclePhotoByIdHelper findVehiclePhotoByIdHelper;
    private final ValidateImageHelper validateImageHelper;
    private final VehicleFilesRepository vehicleFilesRepository;
    private final FileStorage fileStorage;
    private final FileMapper fileMapper;

    @Transactional
    public FileResponse execute(
            UUID vehicleId,
            UUID photoId,
            MultipartFile newPhoto,
            UserEntity currentUser
    ) {
        UUID prefectureId = currentUser.getPrefecture().getId();
        this.validateImageHelper.execute(newPhoto);

        VehicleFilesEntity photo = findVehiclePhotoByIdHelper.execute(photoId, vehicleId, prefectureId);

        fileStorage.delete(photo.getObjectKey());

        photo.update(newPhoto.getOriginalFilename(), newPhoto.getContentType(), newPhoto.getSize());
        fileStorage.upload(newPhoto, photo.getObjectKey());

        VehicleFilesEntity updated = vehicleFilesRepository.save(photo);
        return fileMapper.map(updated);
    }

    @Transactional
    public FileResponse execute(
            UUID vehicleId,
            UUID newPhotoId,
            UserEntity currentUser
    ) {
        VehicleEntity vehicleFound = this.findVehicleByIdHelper.execute(vehicleId, currentUser.getPrefecture().getId());
        FileEntity newfileFound = this.findFileByIdHelper.execute(newPhotoId, currentUser.getPrefecture().getId());

        VehicleFilesEntity oldVehiclePhotoFound = this.vehicleFilesRepository.findPhotoByVehicleIdAndPrefectureId(vehicleId, currentUser.getPrefecture().getId())
                .orElse(null);

        if (oldVehiclePhotoFound != null) {
            this.fileStorage.delete(oldVehiclePhotoFound.getObjectKey());
            this.vehicleFilesRepository.delete(oldVehiclePhotoFound);
        }

        VehicleFilesEntity newVehiclePhoto = VehicleFilesEntity
                .builder()
                .vehicle(vehicleFound)
                .file(newfileFound)
                .build();

        newVehiclePhoto.setFileCategory(FileCategory.VEHICLE_PHOTO);
        this.fileStorage.moveObject(newVehiclePhoto.getObjectKey(), newVehiclePhoto.generateObjectKey());

        return this.fileMapper.map(this.vehicleFilesRepository.save(newVehiclePhoto));
    }
}
