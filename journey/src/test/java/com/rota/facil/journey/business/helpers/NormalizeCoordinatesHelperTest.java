package com.rota.facil.journey.business.helpers;
import com.rota.facil.journey.fixture.JourneyFixture;
import com.rota.facil.journey.persistence.entities.*;
import com.rota.facil.journey.persistence.repositories.*;
import com.rota.facil.journey.http.exceptions.*;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.users.domain.Role;
import com.rota.facil.places.persistence.entitites.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class NormalizeCoordinatesHelperTest {
 private final NormalizeCoordinatesHelper helper = new NormalizeCoordinatesHelper();
 @Test void preservesLongitudeLatitudeAndVisitOrder() { TripEntity trip=JourneyFixture.trip(); trip.setLatitude(-6.1); trip.setLongitude(-38.1); BoardPointEntity point=BoardPointEntity.builder().latitude(-6.2).longitude(-38.2).build(); InstitutionEntity institution=InstitutionEntity.builder().latitude(-6.3).longitude(-38.3).build(); assertEquals("-38.1,-6.1;-38.2,-6.2;-38.3,-6.3",helper.execute(List.of(point),List.of(institution),trip)); }
 @Test void returnsOnlyTripCoordinatesWithoutStops() { TripEntity trip=JourneyFixture.trip(); trip.setLatitude(-6.1); trip.setLongitude(-38.1); assertEquals("-38.1,-6.1",helper.execute(List.of(),List.of(),trip)); }
}
