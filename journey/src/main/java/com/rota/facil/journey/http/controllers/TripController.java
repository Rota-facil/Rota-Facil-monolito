package com.rota.facil.journey.http.controllers;

import com.rota.facil.journey.business.helpers.trips.GeneratePathTripBrutForceHelper;
import com.rota.facil.journey.business.helpers.trips.GeneratePathTripNearestNeighborHelper;
import com.rota.facil.journey.business.useCases.trips.ListTripsTodayUseCase;
import com.rota.facil.journey.business.useCases.routes.ValidateCheckinUseCase;
import com.rota.facil.journey.business.useCases.trips.*;
import com.rota.facil.journey.http.dto.request.routes.UserLocationCheakinRequest;
import com.rota.facil.journey.http.dto.request.trips.CreateTripRequest;
import com.rota.facil.journey.http.dto.request.trips.CancelTripRequest;
import com.rota.facil.journey.http.dto.request.trips.JoinInTripRequest;
import com.rota.facil.journey.http.dto.response.trips.*;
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
@RequestMapping("/trips")
@RequiredArgsConstructor
public class TripController {
    private final CreateTripUseCase createTripUseCase;
    private final ValidateCheckinUseCase validateCheckinUseCase;
    private final JoinInTripUseCase joinInTripUseCase;
    private final LeaveTripUseCase leaveTripUseCase;
    private final InitTripUseCase initTripUseCase;
    private final CancelTripUseCase cancelTripUseCase;
    private final ReturnTripUseCase returnTripUseCase;
    private final ListMyTripsTodayUseCase listMyTripsTodayUseCase;
    private final ListStudentsOfTripUseCase listStudentsOfTripUseCase;
    private final DeactivateTripUseCase deactivateTripUseCase;
    private final ListTripsTodayUseCase listTripsTodayUseCase;
    private final fetchTripWithDetailsUseCase fetchTripWithDetailsUseCase;
    private final ProcessTripUseCase processTripUseCase;

    @PostMapping("/teste/forca")
    public ResponseEntity<Void> forca() {
//        this.generatePathTripBrutForceHelper.execute();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/teste/vizinhos")
    public ResponseEntity<Void> visinhos() {
//        this.generatePathTripNearestNeighborHelper.execute();
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{tripId}/process")
    public ResponseEntity<Void> process(
            @PathVariable UUID tripId,
            @RequestParam(value = "latitude") Double latitude,
            @RequestParam(value = "longitude") Double longitude,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        this.processTripUseCase.execute(tripId, latitude, longitude, currentUser);
        return ResponseEntity.ok().build();
    }

    @PostMapping
    public ResponseEntity<TripResponse> createTrip(
            @Valid @RequestBody CreateTripRequest request,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.createTripUseCase.execute(currentUser, request));
    }

    @PostMapping("/{tripId}/checkin")
    public ResponseEntity<Void> validateCheckin(
        @PathVariable UUID tripId,
        @AuthenticationPrincipal UserEntity currentUser,
        @RequestBody UserLocationCheakinRequest request
    ) {
        this.validateCheckinUseCase.execute(tripId, currentUser, request);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{tripId}/join")
    public ResponseEntity<TripUserResponse> join(
            @PathVariable UUID tripId,
            @AuthenticationPrincipal UserEntity currentUser,
            @RequestBody JoinInTripRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.joinInTripUseCase.execute(tripId, currentUser, request));
    }

    @PostMapping("/{tripId}/exit")
    public ResponseEntity<Void> exit(
            @PathVariable UUID tripId,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        this.leaveTripUseCase.execute(tripId, currentUser);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{tripId}/init")
    public ResponseEntity<TripResponse> initTrip(
            @PathVariable UUID tripId,
            @AuthenticationPrincipal UserEntity currentUser,
            @RequestBody VehicleCoordinateRequest request
    ) {
        return ResponseEntity.ok(this.initTripUseCase.execute(currentUser, tripId, request));
    }

    @PostMapping("/{tripId}/return")
    public ResponseEntity<TripResponse> returnTrip(
            @PathVariable UUID tripId,
            @AuthenticationPrincipal UserEntity currentUser,
            @Valid @RequestBody(required = false) VehicleCoordinateRequest request
    ) {
        return ResponseEntity.ok(this.returnTripUseCase.execute(currentUser, tripId, request));
    }

    @PostMapping("/{tripId}/cancel")
    public ResponseEntity<TripResponse> cancelTrip(
            @PathVariable UUID tripId,
            @AuthenticationPrincipal UserEntity currentUser,
            @Valid @RequestBody CancelTripRequest request
    ) {
        return ResponseEntity.ok(this.cancelTripUseCase.execute(currentUser, tripId, request));
    }

    @GetMapping("/today")
    public ResponseEntity<Page<TripResponse>> listToday(
            @AuthenticationPrincipal UserEntity currentUser,
            @ParameterObject @PageableDefault Pageable pageable
            ) {
        return ResponseEntity.ok(this.listTripsTodayUseCase.execute(currentUser, pageable));
    }

    @GetMapping("/my-today")
    public ResponseEntity<List<TripResponse>> myTripsToday(@AuthenticationPrincipal UserEntity currentUser) {
        return ResponseEntity.ok(this.listMyTripsTodayUseCase.execute(currentUser));
    }

    @GetMapping("/{tripId}")
    public ResponseEntity<TripResponseWithDetailsResponse> fetch(
            @AuthenticationPrincipal UserEntity currentUser,
            @PathVariable UUID tripId
    ) {
        return ResponseEntity.ok(this.fetchTripWithDetailsUseCase.execute(currentUser, tripId));
    }

    @GetMapping("/{tripId}/students")
    public ResponseEntity<List<TripStudentsResponse>> listStudentsOfTrip(
            @PathVariable UUID tripId,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        return ResponseEntity.ok(this.listStudentsOfTripUseCase.execute(currentUser, tripId));
    }

    @DeleteMapping("/{tripId}")
    public ResponseEntity<Void> deleteTrip(
            @PathVariable UUID tripId,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        this.deactivateTripUseCase.execute(tripId, currentUser);
        return ResponseEntity.ok().build();
    }
}
