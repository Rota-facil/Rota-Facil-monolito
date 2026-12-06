package com.rota.facil.journey.business.useCases.trips;
import com.rota.facil.journey.fixture.JourneyFixture;
import com.rota.facil.journey.persistence.entities.*;
import com.rota.facil.journey.persistence.repositories.*;
import com.rota.facil.journey.persistence.mappers.*;
import com.rota.facil.journey.http.dto.response.trips.*;
import com.rota.facil.journey.http.dto.request.trips.CancelTripRequest;
import com.rota.facil.journey.http.exceptions.*;
import com.rota.facil.journey.business.helpers.trips.*;
import com.rota.facil.journey.domain.*;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.domain.*;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import com.rota.facil.vehicles.domain.VehicleStatus;
import com.rota.facil.messaging.events.internal.*;
import com.rota.facil.client.http.controllers.OSRMHttpClient;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

final class TripUseCaseFixture { private TripUseCaseFixture() {}
static UserEntity user(Role role) { return UserEntity.builder().id(UUID.randomUUID()).name("Usuario").email("teste@example.com").role(role).prefecture(PrefectureEntity.builder().id(UUID.randomUUID()).build()).build(); }
static TripResponse response(TripEntity t) { return new TripResponse(t.getId(),t.getName(),t.getReasonOfCancellation(),t.getStudents(),t.getLatitude(),t.getLongitude(),t.getCreatedAt(),null,null,t.getActualStatus().name(),List.of()); }
}
