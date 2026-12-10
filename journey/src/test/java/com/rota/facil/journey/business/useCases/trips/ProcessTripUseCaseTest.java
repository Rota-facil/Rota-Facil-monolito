package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.journey.business.helpers.trips.*;
import com.rota.facil.journey.domain.Progress;
import com.rota.facil.journey.http.exceptions.TripNotFoundException;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.places.persistence.entitites.*;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcessTripUseCaseTest {
    @Mock TripRepository tripRepository;
    @Mock ProcessInstitutionArrivalHelper institutions;
    @Mock ProcessBoardPointArrivalHelper points;
    @InjectMocks ProcessTripUseCase useCase;

    private TripEntity trip(UserEntity driver, Progress state) {
        var trip = TripEntity.builder().id(UUID.randomUUID()).prefectureId(driver.getPrefecture().getId())
                .vehicle(VehicleEntity.builder().driver(driver).build()).actualStatus(state).build();
        when(tripRepository.findByIdForUpdate(trip.getId())).thenReturn(Optional.of(trip));
        return trip;
    }

    @ParameterizedTest
    @EnumSource(value = Progress.class, names = {"NOT_STARTED", "STARTED_FINISHED", "CANCELLED", "RETURN_FINISHED"})
    void shouldUpdatePositionWithoutVisitsOutsideAnActiveLeg(Progress state) {
        var driver = TripUseCaseFixture.user(Role.DRIVER);
        var trip = trip(driver, state);
        useCase.execute(trip.getId(), -6.1, -38.2, driver);
        verifyNoInteractions(institutions, points);
        verify(tripRepository, never()).findInstitutionsByIdAndCoordinates(any(), any(), any());
        assertEquals(-38.2, trip.getGeom().getX());
        assertEquals(-6.1, trip.getGeom().getY());
    }

    @Test void shouldProcessAllNearbyPlacesWithInstitutionsLastOnGoing() {
        var driver = TripUseCaseFixture.user(Role.DRIVER);
        var trip = trip(driver, Progress.STARTED);
        var first = InstitutionEntity.builder().id(UUID.randomUUID()).build();
        var second = InstitutionEntity.builder().id(UUID.randomUUID()).build();
        var point = BoardPointEntity.builder().id(UUID.randomUUID()).build();
        when(tripRepository.findInstitutionsByIdAndCoordinates(trip.getId(), -6.1, -38.2)).thenReturn(List.of(first, second));
        when(tripRepository.findBoardPointsByIdAndCoordinates(trip.getId(), -6.1, -38.2)).thenReturn(List.of(point));
        useCase.execute(trip.getId(), -6.1, -38.2, driver);
        var order = inOrder(institutions, points);
        order.verify(points).execute(eq(trip), eq(point), any());
        order.verify(institutions).execute(eq(trip), eq(first), any());
        order.verify(institutions).execute(eq(trip), eq(second), any());
        assertEquals(-38.2, trip.getGeom().getX());
        assertEquals(-6.1, trip.getGeom().getY());
    }

    @Test void shouldProcessInstitutionsBeforeFinalBoardPointOnReturn() {
        var driver = TripUseCaseFixture.user(Role.DRIVER);
        var trip = trip(driver, Progress.RETURN_STARTED);
        var institution = InstitutionEntity.builder().id(UUID.randomUUID()).build();
        var point = BoardPointEntity.builder().id(UUID.randomUUID()).build();
        when(tripRepository.findInstitutionsByIdAndCoordinates(trip.getId(), -6.1, -38.2)).thenReturn(List.of(institution));
        when(tripRepository.findBoardPointsByIdAndCoordinates(trip.getId(), -6.1, -38.2)).thenReturn(List.of(point));
        useCase.execute(trip.getId(), -6.1, -38.2, driver);
        var order = inOrder(institutions, points);
        order.verify(institutions).execute(eq(trip), eq(institution), any());
        order.verify(points).execute(eq(trip), eq(point), any());
    }

    @Test void shouldRejectAnotherDriverAndAnotherPrefecture() {
        var driver = TripUseCaseFixture.user(Role.DRIVER);
        var trip = trip(driver, Progress.STARTED);
        var other = TripUseCaseFixture.user(Role.DRIVER);
        other.setPrefecture(driver.getPrefecture());
        assertThrows(TripNotFoundException.class, () -> useCase.execute(trip.getId(), 0., 0., other));
        var admin = TripUseCaseFixture.user(Role.ADMIN);
        assertThrows(TripNotFoundException.class, () -> useCase.execute(trip.getId(), 0., 0., admin));
        verifyNoInteractions(institutions, points);
    }
}
