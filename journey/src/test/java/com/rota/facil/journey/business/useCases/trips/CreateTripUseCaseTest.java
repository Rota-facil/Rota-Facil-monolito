package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.journey.business.helpers.routes.FindRouteByIdHelper;
import com.rota.facil.journey.http.dto.request.trips.CreateTripRequest;
import com.rota.facil.journey.http.exceptions.CreateTripException;
import com.rota.facil.journey.persistence.entities.RouteEntity;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.mappers.TripMapper;
import com.rota.facil.journey.persistence.repositories.RouteRecurringRepository;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.users.domain.Role;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateTripUseCaseTest {
    @Mock FindRouteByIdHelper findRouteByIdHelper;
    @Mock TripRepository tripRepository;
    @Mock RouteRecurringRepository routeRecurringRepository;
    @Mock TripMapper tripMapper;
    @Mock AuditEventRequestedEventSend auditEventRequestedEventSend;
    @InjectMocks CreateTripUseCase useCase;

    @ParameterizedTest @NullSource @ValueSource(strings = "Viagem extra")
    void shouldCreateNewActiveTripWhenThereIsNoNonCancelledConflict(String name) {
        var user = TripUseCaseFixture.user(Role.ADMIN);
        var route = RouteEntity.builder().id(UUID.randomUUID()).name("Rota escolar").build();
        var vehicle = VehicleEntity.builder().id(UUID.randomUUID()).build();
        var request = new CreateTripRequest(name, route.getId(), vehicle.getId());
        when(routeRecurringRepository.findVehicleByVehicleIdAndRouteId(vehicle.getId(), route.getId())).thenReturn(Optional.of(vehicle));
        when(findRouteByIdHelper.execute(route.getId())).thenReturn(route);
        when(tripRepository.save(any())).thenAnswer(invocation -> {
            TripEntity trip = invocation.getArgument(0); trip.setId(UUID.randomUUID()); return trip;
        });
        when(tripMapper.map(any(TripEntity.class))).thenAnswer(invocation -> TripUseCaseFixture.response(invocation.getArgument(0)));
        var response = useCase.execute(user, request);
        assertEquals(name == null ? route.getName() : name, response.name());
        assertEquals("NOT_STARTED", response.actualStatus());
        verify(tripRepository).existsNonCancelledTodayByVehicleIdAndRouteIdAndPrefectureId(vehicle.getId(), route.getId(), user.getPrefecture().getId());
        var saved = ArgumentCaptor.forClass(TripEntity.class);
        verify(tripRepository).save(saved.capture());
        assertTrue(saved.getValue().isActive());
        assertSame(vehicle, saved.getValue().getVehicle());
        assertSame(route, saved.getValue().getRoute());
        assertEquals(user.getPrefecture().getId(), saved.getValue().getPrefectureId());
        verify(auditEventRequestedEventSend).execute(any());
    }

    @Test void shouldRejectNonCancelledConflictWithoutSavingOrPublishing() {
        var user = TripUseCaseFixture.user(Role.ADMIN);
        var route = RouteEntity.builder().id(UUID.randomUUID()).build();
        var vehicle = VehicleEntity.builder().id(UUID.randomUUID()).build();
        var request = new CreateTripRequest(null, route.getId(), vehicle.getId());
        when(routeRecurringRepository.findVehicleByVehicleIdAndRouteId(vehicle.getId(), route.getId())).thenReturn(Optional.of(vehicle));
        when(findRouteByIdHelper.execute(route.getId())).thenReturn(route);
        when(tripRepository.existsNonCancelledTodayByVehicleIdAndRouteIdAndPrefectureId(vehicle.getId(), route.getId(), user.getPrefecture().getId())).thenReturn(true);
        assertThrows(CreateTripException.class, () -> useCase.execute(user, request));
        verify(tripRepository, never()).save(any());
        verifyNoInteractions(tripMapper, auditEventRequestedEventSend);
    }

    @Test void shouldStillRequireVehicleAssociationWithRoute() {
        var user = TripUseCaseFixture.user(Role.ADMIN);
        var request = new CreateTripRequest(null, UUID.randomUUID(), UUID.randomUUID());
        assertThrows(CreateTripException.class, () -> useCase.execute(user, request));
        verifyNoInteractions(tripRepository, findRouteByIdHelper, tripMapper, auditEventRequestedEventSend);
    }
}
