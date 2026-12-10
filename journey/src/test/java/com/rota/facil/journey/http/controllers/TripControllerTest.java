package com.rota.facil.journey.http.controllers;

import com.rota.facil.journey.business.useCases.trips.*;
import com.rota.facil.journey.business.useCases.routes.ValidateCheckinUseCase;
import com.rota.facil.journey.http.dto.request.trips.*;
import com.rota.facil.journey.http.dto.response.trips.*;
import com.rota.facil.journey.http.exceptions.TripNotFoundException;
import com.rota.facil.users.persistence.entities.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.util.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TripControllerTest {
    @Mock CreateTripUseCase createTripUseCase;
    @Mock ValidateCheckinUseCase validateCheckinUseCase;
    @Mock JoinInTripUseCase joinInTripUseCase;
    @Mock LeaveTripUseCase leaveTripUseCase;
    @Mock InitTripUseCase initTripUseCase;
    @Mock CancelTripUseCase cancelTripUseCase;
    @Mock ReturnTripUseCase returnTripUseCase;
    @Mock ListMyTripsTodayUseCase listMyTripsTodayUseCase;
    @Mock ListStudentsOfTripUseCase listStudentsOfTripUseCase;
    @Mock DeactivateTripUseCase deactivateTripUseCase;
    @Mock ListTripsTodayUseCase listTripsTodayUseCase;
    @Mock fetchTripWithDetailsUseCase fetchTripWithDetailsUseCase;
    @Mock ProcessTripUseCase processTripUseCase;
    @InjectMocks TripController controller;

    private static UserEntity user() {
        return UserEntity.builder().id(UUID.randomUUID()).build();
    }

    @Test void shouldExitTrip() {
        var id = UUID.randomUUID();
        var user = user();
        var response = controller.exit(id, user);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(leaveTripUseCase).execute(id, user);
    }

    @Test void shouldPropagateExitFailure() {
        var id = UUID.randomUUID();
        var user = user();
        doThrow(new TripNotFoundException()).when(leaveTripUseCase).execute(id, user);
        assertThrows(TripNotFoundException.class, () -> controller.exit(id, user));
        verify(leaveTripUseCase).execute(id, user);
    }

    @Test void shouldJoinTrip() {
        var id = UUID.randomUUID();
        var user = user();
        var request = new JoinInTripRequest(UUID.randomUUID(), UUID.randomUUID(), true, false);
        var expected = new TripUserResponse(null, null, null, null, true, false);
        when(joinInTripUseCase.execute(id, user, request)).thenReturn(expected);
        var response = controller.join(id, user, request);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(joinInTripUseCase).execute(id, user, request);
    }

    @Test void shouldInitializeTrip() {
        var id = UUID.randomUUID();
        var user = user();
        var request = new VehicleCoordinateRequest(-6.1, -38.2);
        var expected = new TripResponse(id, "Viagem", null, 2L, request.latitude(), request.longitude(), LocalDate.of(2026, 12, 7), null, null, "STARTED", List.of());
        when(initTripUseCase.execute(user, id, request)).thenReturn(expected);
        var response = controller.initTrip(id, user, request);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(initTripUseCase).execute(user, id, request);
    }

    @Test void shouldCancelTrip() {
        var id = UUID.randomUUID();
        var user = user();
        var request = new CancelTripRequest("Manutencao");
        var expected = new TripResponse(id, "Viagem", request.reasonOfCancellation(), 2L, null, null, LocalDate.of(2026, 12, 7), null, null, "CANCELLED", List.of());
        when(cancelTripUseCase.execute(user, id, request)).thenReturn(expected);
        var response = controller.cancelTrip(id, user, request);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expected, response.getBody());
        verify(cancelTripUseCase).execute(user, id, request);
    }

    @Test void shouldAcceptReturnWithOrWithoutCoordinates() {
        var id = UUID.randomUUID();
        var user = user();
        var coordinates = new VehicleCoordinateRequest(-6.1, -38.2);
        assertEquals(HttpStatus.OK, controller.returnTrip(id, user, coordinates).getStatusCode());
        verify(returnTripUseCase).execute(user, id, coordinates);
        assertEquals(HttpStatus.OK, controller.returnTrip(id, user, null).getStatusCode());
        verify(returnTripUseCase).execute(user, id, null);
    }
}
