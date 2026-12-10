package com.rota.facil.journey.business.useCases.routes;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;

import com.rota.facil.journey.business.helpers.routes.CreateRouteRecurringHelper;
import com.rota.facil.journey.business.helpers.trips.GeneratePathTripNearestNeighborHelper;
import com.rota.facil.journey.domain.Shift;
import com.rota.facil.journey.http.dto.request.routes.CreateRouteRequest;
import com.rota.facil.journey.http.dto.response.routes.RouteVehiclesResponse;
import com.rota.facil.journey.persistence.entities.RouteEntity;
import com.rota.facil.journey.persistence.mappers.RouteMapper;
import com.rota.facil.journey.persistence.repositories.RouteRecurringRepository;
import com.rota.facil.journey.persistence.repositories.RouteRepository;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.places.persistence.repositories.BoardPointRepository;
import com.rota.facil.places.persistence.repositories.InstitutionRepository;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateRouteUseCaseTest {
    @Mock RouteRepository routeRepository;
    @Mock RouteRecurringRepository recurringRepository;
    @Mock VehicleRepository vehicleRepository;
    @Mock TripRepository tripRepository;
    @Mock InstitutionRepository institutionRepository;
    @Mock BoardPointRepository boardPointRepository;
    @Mock GeneratePathTripNearestNeighborHelper pathHelper;
    @Mock private AuditEventRequestedEventSend auditEventRequestedEventSend;

    @ParameterizedTest
    @ValueSource(ints = {0, 2})
    void shouldReturnCreatedRouteWithItsSavedVehicles(int vehicleCount) {
        var vehicles = IntStream.range(0, vehicleCount)
                .mapToObj(index -> VehicleEntity.builder()
                        .id(UUID.randomUUID())
                        .plate("E2E000" + index)
                        .build())
                .toList();
        var vehicleIds = vehicles.stream().map(VehicleEntity::getId).toList();
        var request = new CreateRouteRequest(
                Shift.MORNING, "Rota escolar", LocalTime.of(6, 30), LocalTime.of(12, 0),
                LocalTime.of(7, 30), LocalTime.of(13, 0), List.of(), vehicleIds,
                List.of(), List.of());
        var user = UserEntity.builder()
                .id(UUID.randomUUID()).name("Administrador").email("admin@example.test")
                .role(Role.ADMIN)
                .prefecture(PrefectureEntity.builder().id(UUID.randomUUID()).build())
                .build();

        when(institutionRepository.findAllById(List.of())).thenReturn(List.of());
        when(boardPointRepository.findAllById(List.of())).thenReturn(List.of());
        when(vehicleRepository.findAllById(vehicleIds)).thenReturn(vehicles);
        when(routeRepository.save(any(RouteEntity.class))).thenAnswer(invocation -> {
            RouteEntity route = invocation.getArgument(0);
            route.setId(UUID.randomUUID());
            return route;
        });
        when(recurringRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var helper = new CreateRouteRecurringHelper(recurringRepository, vehicleRepository);
        var useCase = new CreateRouteUseCase(helper, pathHelper, tripRepository,
                routeRepository, recurringRepository, institutionRepository, boardPointRepository,
                Mappers.getMapper(RouteMapper.class), auditEventRequestedEventSend);

        var response = useCase.execute(user, request);

        assertEquals(request.name(), response.name());
        assertEquals(user.getPrefecture().getId(), response.prefectureId());
        assertEquals(vehicles.stream()
                .map(vehicle -> new RouteVehiclesResponse(vehicle.getId(), vehicle.getPlate()))
                .toList(), response.vehicles());
    }
}
