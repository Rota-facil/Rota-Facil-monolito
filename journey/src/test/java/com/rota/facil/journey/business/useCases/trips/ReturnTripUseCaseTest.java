package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.journey.business.helpers.trips.*;
import com.rota.facil.journey.domain.*;
import com.rota.facil.journey.http.exceptions.TripCannotBeReturnInit;
import com.rota.facil.journey.persistence.entities.*;
import com.rota.facil.journey.persistence.mappers.TripMapper;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.users.domain.Role;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReturnTripUseCaseTest {
    @Mock ValidateTripStartAccessHelper validateTripStartAccessHelper;
    @Mock com.rota.facil.journey.persistence.repositories.TripUserRepository tripUserRepository;
    @Mock CalculateDelayHelper calculateDelayHelper;
    @Mock GeneratePathTripNearestNeighborHelper generatePathTripNearestNeighborHelper;
    @Mock FindTripByIdAndPrefectureHelper findTripByIdAndPrefectureHelper;
    @Mock RegisterIgnoredBoardPointsHelper registerIgnoredBoardPointsHelper;
    @Mock RegisterIgnoredInstitutionsHelper registerIgnoredInstitutionsHelper;
    @Mock TripRepository tripRepository;
    @Mock TripMapper tripMapper;
    @Mock AuditEventRequestedEventSend auditEventRequestedEventSend;
    @InjectMocks ReturnTripUseCase useCase;

    @Test void shouldStartReturnOnlyAfterGoingFinished() {
        var user = TripUseCaseFixture.user(Role.DRIVER);
        var trip = TripEntity.builder().id(UUID.randomUUID()).name("Viagem").actualStatus(Progress.STARTED_FINISHED)
                .route(RouteEntity.builder().return_(LocalTime.of(17, 0)).build()).build();
        when(findTripByIdAndPrefectureHelper.executeForUpdate(trip.getId(), user.getPrefecture().getId())).thenReturn(trip);
        when(tripUserRepository.existsReturningStudents(trip.getId())).thenReturn(true);
        when(tripRepository.save(trip)).thenReturn(trip);
        useCase.execute(user, trip.getId(), new com.rota.facil.journey.http.dto.response.trips.VehicleCoordinateRequest(-6.1, -38.2));
        assertEquals(Progress.RETURN_STARTED, trip.getActualStatus());
        assertEquals(-6.1, trip.getLatitude());
        assertEquals(-38.2, trip.getLongitude());
        verify(validateTripStartAccessHelper).execute(trip, user);
        verify(registerIgnoredInstitutionsHelper).execute(trip, TripOrientation.RETURN);
        verify(registerIgnoredBoardPointsHelper).execute(trip, TripOrientation.RETURN);
        verify(generatePathTripNearestNeighborHelper).execute(List.of(), List.of(), trip, TripOrientation.RETURN);
    }

    @ParameterizedTest
    @EnumSource(value = Progress.class, mode = EnumSource.Mode.EXCLUDE, names = "STARTED_FINISHED")
    void shouldRejectReturnFromOtherStates(Progress state) {
        var user = TripUseCaseFixture.user(Role.DRIVER);
        var trip = TripEntity.builder().id(UUID.randomUUID()).actualStatus(state).build();
        when(findTripByIdAndPrefectureHelper.executeForUpdate(trip.getId(), user.getPrefecture().getId())).thenReturn(trip);
        assertThrows(TripCannotBeReturnInit.class, () -> useCase.execute(user, trip.getId(), new com.rota.facil.journey.http.dto.response.trips.VehicleCoordinateRequest(-6.1, -38.2)));
        verifyNoInteractions(tripRepository, generatePathTripNearestNeighborHelper, auditEventRequestedEventSend);
    }

    @Test void shouldRejectReturnWithoutStudentsBeforeChangingPositionOrState() {
        var user = TripUseCaseFixture.user(Role.DRIVER);
        var trip = TripEntity.builder().id(UUID.randomUUID()).actualStatus(Progress.STARTED_FINISHED).build();
        when(findTripByIdAndPrefectureHelper.executeForUpdate(trip.getId(), user.getPrefecture().getId())).thenReturn(trip);
        assertThrows(TripCannotBeReturnInit.class, () -> useCase.execute(user, trip.getId(),
                new com.rota.facil.journey.http.dto.response.trips.VehicleCoordinateRequest(-6.1, -38.2)));
        assertEquals(Progress.STARTED_FINISHED, trip.getActualStatus());
        assertEquals(0.0, trip.getLatitude());
        verifyNoInteractions(generatePathTripNearestNeighborHelper, tripRepository, auditEventRequestedEventSend);
    }


    @Test void shouldKeepStoredPositionWhenReturnHasNoBody() {
        var user = TripUseCaseFixture.user(Role.DRIVER);
        var trip = TripEntity.builder().id(UUID.randomUUID()).name("Viagem").actualStatus(Progress.STARTED_FINISHED)
                .latitude(-6.5).longitude(-38.5).route(RouteEntity.builder().return_(LocalTime.of(17, 0)).build()).build();
        when(findTripByIdAndPrefectureHelper.executeForUpdate(trip.getId(), user.getPrefecture().getId())).thenReturn(trip);
        when(tripUserRepository.existsReturningStudents(trip.getId())).thenReturn(true);
        when(tripRepository.save(trip)).thenReturn(trip);
        useCase.execute(user, trip.getId(), null);
        assertEquals(Progress.RETURN_STARTED, trip.getActualStatus());
        assertEquals(-6.5, trip.getLatitude());
        assertEquals(-38.5, trip.getLongitude());
        verify(generatePathTripNearestNeighborHelper).execute(List.of(), List.of(), trip, TripOrientation.RETURN);
    }
}
