package com.rota.facil.journey.http.controllers;

import com.rota.facil.journey.business.useCases.routes.*;
import com.rota.facil.journey.http.dto.request.routes.CreateRouteRequest;
import com.rota.facil.journey.http.dto.request.routes.UpdateRouteRequest;
import com.rota.facil.journey.http.dto.response.routes.RouteResponse;
import com.rota.facil.journey.http.dto.response.routes.RouteInterpretationResponse;
import com.rota.facil.client.http.dto.request.heatMaps.PointRequest;
import com.rota.facil.client.http.dto.response.heatMaps.HeatpMapResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/routes")
@RequiredArgsConstructor
public class RouteController {
    private final CreateRouteUseCase createRouteUseCase;
    private final ListRoutesUseCase listRoutesUseCase;
    private final FetchRouteByIdUseCase fetchRouteByIdUseCase;
    private final UpdateRouteUseCase updateRouteUseCase;
    private final DeactivateRouteUseCase deactivateRouteUseCase;
    private final GenerateHeatMapRouteUseCase generateHeatMapRouteUseCase;
    private final ListRouteHeatMapPointsUseCase listRouteHeatMapPointsUseCase;
    private final GenerateRouteInterpretationUseCase generateRouteInterpretationUseCase;
    private final ListRouteInterpretationsUseCase listRouteInterpretationsUseCase;
    private final DeleteRouteInterpretationUseCase deleteRouteInterpretationUseCase;

    @PostMapping
    public ResponseEntity<RouteResponse> createRoute(
            @Valid @RequestBody CreateRouteRequest request,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.createRouteUseCase.execute(currentUser, request));
    }

    @PostMapping("/heat-map/{routeId}")
    public ResponseEntity<HeatpMapResponse> generateHeatMapRoute(
            @PathVariable UUID routeId,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        return ResponseEntity.ok(generateHeatMapRouteUseCase.execute(routeId, currentUser));
    }

    @GetMapping("/heat-map/{routeId}/points")
    public ResponseEntity<List<PointRequest>> listHeatMapPoints(
            @PathVariable UUID routeId,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        return ResponseEntity.ok(listRouteHeatMapPointsUseCase.execute(routeId, currentUser));
    }

    @PostMapping("/{routeId}/interpreter")
    public ResponseEntity<RouteInterpretationResponse> interpretRoute(
            @PathVariable UUID routeId,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        return ResponseEntity.ok(generateRouteInterpretationUseCase.execute(routeId, currentUser));
    }

    @GetMapping("/{routeId}/interpretations")
    public ResponseEntity<List<RouteInterpretationResponse>> listInterpretations(
            @PathVariable UUID routeId,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        return ResponseEntity.ok(listRouteInterpretationsUseCase.execute(routeId, currentUser));
    }

    @DeleteMapping("/{routeId}/interpretations/{interpretationId}")
    public ResponseEntity<Void> deleteInterpretation(
            @PathVariable UUID routeId,
            @PathVariable UUID interpretationId,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        deleteRouteInterpretationUseCase.execute(routeId, interpretationId, currentUser);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<Page<RouteResponse>> listRoutes(
            @AuthenticationPrincipal UserEntity currentUser,
            @ParameterObject @PageableDefault Pageable pageable
            ) {
        return ResponseEntity.ok(this.listRoutesUseCase.execute(currentUser, pageable));
    }

    @GetMapping("/{routeId}")
    public ResponseEntity<RouteResponse> fetchRoute(
            @AuthenticationPrincipal UserEntity currentUser,
            @PathVariable UUID routeId
            ) {
        return ResponseEntity.ok(this.fetchRouteByIdUseCase.execute(currentUser, routeId));
    }

    @PutMapping("/{routeId}")
    public ResponseEntity<RouteResponse> updateRoute(
            @PathVariable UUID routeId,
            @AuthenticationPrincipal UserEntity currentUser,
            @RequestBody UpdateRouteRequest request
    ) {
        return ResponseEntity.ok(this.updateRouteUseCase.execute(currentUser, request, routeId));
    }

    @DeleteMapping("{routeId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID routeId,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        this.deactivateRouteUseCase.execute(currentUser, routeId);
        return ResponseEntity.ok().build();
    }
}
