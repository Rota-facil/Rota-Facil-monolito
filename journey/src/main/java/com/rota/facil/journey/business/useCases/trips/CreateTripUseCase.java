package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.journey.business.helpers.routes.FindRouteByIdHelper;
import com.rota.facil.journey.http.exceptions.CreateTripException;
import com.rota.facil.journey.http.dto.request.trips.CreateTripRequest;
import com.rota.facil.journey.http.dto.response.trips.TripResponse;
import com.rota.facil.journey.persistence.entities.RouteEntity;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.mappers.TripMapper;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.journey.persistence.repositories.RouteRecurringRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;

@UseCase
@RequiredArgsConstructor
public class CreateTripUseCase {
    private final FindRouteByIdHelper findRouteByIdHelper;
    private final TripRepository tripRepository;
    private final RouteRecurringRepository routeRecurringRepository;
    private final TripMapper tripMapper;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

    public TripResponse execute(UserEntity currentUser, CreateTripRequest request) {
        VehicleEntity validVehicleForTripFound = this.routeRecurringRepository.findVehicleByVehicleIdAndRouteId(request.vehicleId(), request.routeId())
                .orElseThrow(() -> new CreateTripException("Deve existir associação existente entre o veículo e a rota"));

        RouteEntity routeFound = this.findRouteByIdHelper.execute(request.routeId());

        if (tripRepository.existsNonCancelledTodayByVehicleIdAndRouteIdAndPrefectureId(
                request.vehicleId(), request.routeId(), currentUser.getPrefecture().getId()))
            throw new CreateTripException("Já existe uma viagem cadastrada que possui esse veículo e rota associados");

        TripEntity newTripAdded = this.tripRepository.save(
                TripEntity.builder()
                        .name((request.name() != null) ? request.name() : routeFound.getName())
                        .vehicle(validVehicleForTripFound)
                        .route(routeFound)
                        .prefectureId(currentUser.getPrefecture().getId())
                        .build()
        );

        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "CREATE", "TRIP", newTripAdded.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "criou a viagem", newTripAdded.getName(), newTripAdded.getId()), java.util.Map.of(), AuditDetails.snapshot("name", newTripAdded.getName(), "active", newTripAdded.isActive()),
                java.util.List.of("name", "active")
        ));
        return tripMapper.map(newTripAdded);
    }

}
