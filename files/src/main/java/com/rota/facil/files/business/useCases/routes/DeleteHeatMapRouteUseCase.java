package com.rota.facil.files.business.useCases.routes;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.files.persistence.repositories.RouteFilesRepository;
import com.rota.facil.files.storage.FileStorage;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class DeleteHeatMapRouteUseCase {
    private final RouteFilesRepository routeFilesRepository;
    private final FileStorage fileStorage;

    public void execute(UUID fileId) {
        routeFilesRepository.findById(fileId).ifPresent(file -> {
            fileStorage.delete(file.getObjectKey());
            routeFilesRepository.delete(file);
        });
    }
}
