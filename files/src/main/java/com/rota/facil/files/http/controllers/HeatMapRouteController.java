package com.rota.facil.files.http.controllers;

import com.rota.facil.files.business.useCases.routes.UploadHeatMapRouteUseCase;
import com.rota.facil.files.business.useCases.routes.ListHeatMapRoutesUseCase;
import com.rota.facil.files.business.useCases.routes.DeleteHeatMapRouteUseCase;
import com.rota.facil.files.http.dto.response.FileResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/files/heat-map")
@RequiredArgsConstructor
public class HeatMapRouteController {
    private final UploadHeatMapRouteUseCase uploadHeatMapRouteUseCase;
    private final ListHeatMapRoutesUseCase listHeatMapRoutesUseCase;
    private final DeleteHeatMapRouteUseCase deleteHeatMapRouteUseCase;

    @PostMapping(value = "/{routeId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FileResponse> upload(
            @PathVariable UUID routeId,
            @RequestPart("file") MultipartFile file,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        return ResponseEntity.ok(uploadHeatMapRouteUseCase.execute(routeId, file, currentUser));
    }

    @GetMapping("/{routeId}/all")
    public ResponseEntity<List<FileResponse>> list(@PathVariable UUID routeId) {
        return ResponseEntity.ok(listHeatMapRoutesUseCase.execute(routeId));
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<Void> delete(@PathVariable UUID fileId) {
        deleteHeatMapRouteUseCase.execute(fileId);
        return ResponseEntity.noContent().build();
    }
}
