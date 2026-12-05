package com.rota.facil.files.business.useCases.routes;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.files.http.dto.response.FileResponse;
import com.rota.facil.files.http.mappers.FileMapper;
import com.rota.facil.files.persistence.repositories.RouteFilesRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class ListHeatMapRoutesUseCase {
    private final RouteFilesRepository routeFilesRepository;
    private final FileMapper fileMapper;

    public List<FileResponse> execute(UUID routeId) {
        return routeFilesRepository.findAllByRouteIdOrderByFileCreatedAtDesc(routeId)
                .stream()
                .map(fileMapper::map)
                .toList();
    }
}
