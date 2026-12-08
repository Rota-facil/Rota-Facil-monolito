package com.rota.facil.journey.business.helpers.trips;

import com.rota.facil.journey.persistence.entities.*;
import com.rota.facil.journey.persistence.repositories.TripUserRepository;
import com.rota.facil.messaging.events.internal.*;
import com.rota.facil.places.persistence.entitites.*;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TripNotificationEventFactoryTest {
    @Mock TripUserRepository repository;
    @InjectMocks TripNotificationEventFactory factory;

    private static UserEntity user(String name, String email) {
        return UserEntity.builder().id(UUID.randomUUID()).name(name).email(email).build();
    }
    private static TripEntity trip(UserEntity driver) {
        return TripEntity.builder().id(UUID.randomUUID()).prefectureId(UUID.randomUUID()).name("Rota escolar").reasonOfCancellation("Manutencao").vehicle(VehicleEntity.builder().driver(driver).build()).build();
    }
    private static NotificationRecipient recipient(UserEntity user) {
        return new NotificationRecipient(user.getId(), user.getName());
    }

    @Test void shouldBuildLifecycleNotifications() {
        var driver = user("Motorista", null);
        var student = user("Aluno", null);
        var trip = trip(driver);
        var students = List.of(recipient(student));
        when(repository.findAllByTripId(trip.getId())).thenReturn(List.of(TripUserEntity.builder().student(student).build(), TripUserEntity.builder().build()));
        assertEquals(new TripStartedNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(), recipient(driver), students), factory.startedNotification(trip));
        assertEquals(new TripCancelledNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(), trip.getReasonOfCancellation(), recipient(driver), students), factory.cancelledNotification(trip));
        assertEquals(new TripFinishedNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(), recipient(driver), students), factory.finishedNotification(trip));
        verify(repository, times(3)).findAllByTripId(trip.getId());
    }

    @Test void shouldBuildJoinAndLeaveNotificationsWithoutQueryingStudents() {
        var driver = user("Motorista", null);
        var student = recipient(user("Aluno", null));
        var trip = trip(driver);
        assertEquals(new StudentJoinedTripNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(), recipient(driver), student), factory.studentJoined(trip, student));
        assertEquals(new StudentLeftTripNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(), recipient(driver), student), factory.studentLeft(trip, student));
        verifyNoInteractions(repository);
    }

    @Test void shouldHandleMissingDriverAndStudents() {
        var trip = trip(null);
        trip.setVehicle(null);
        when(repository.findAllByTripId(trip.getId())).thenReturn(List.of());
        assertEquals(new TripStartedNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(), null, List.of()), factory.startedNotification(trip));
        verify(repository).findAllByTripId(trip.getId());
    }

    @Test void shouldFilterBoardPointRecipientsByDirectionAndRemoveDuplicates() {
        var trip = trip(null);
        var point = BoardPointEntity.builder().id(UUID.randomUUID()).name("Ponto A").build();
        var other = BoardPointEntity.builder().id(UUID.randomUUID()).build();
        var student = user("Aluno A", null);
        var returning = user("Aluno B", null);
        var going = TripUserEntity.builder().student(student).boardPoint(point).going(true).return_(false).build();
        when(repository.findAllByTripId(trip.getId())).thenReturn(List.of(going, going,
            TripUserEntity.builder().student(returning).boardPoint(point).going(false).return_(true).build(),
            TripUserEntity.builder().student(student).boardPoint(other).build(), TripUserEntity.builder().build()));
        assertEquals(new BoardPointArrivalNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(), point.getId(), point.getName(), false, null, List.of(recipient(student))), factory.boardPointArrival(trip, point, false));
        assertEquals(new BoardPointArrivalNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(), point.getId(), point.getName(), true, null, List.of(recipient(returning))), factory.boardPointArrival(trip, point, true));
        verify(repository, times(2)).findAllByTripId(trip.getId());
    }

    @Test void shouldFilterInstitutionRecipientsByDirectionAndRemoveDuplicates() {
        var trip = trip(null);
        var institution = InstitutionEntity.builder().id(UUID.randomUUID()).name("Escola A").build();
        var other = InstitutionEntity.builder().id(UUID.randomUUID()).build();
        var student = user("Aluno A", null);
        var returning = user("Aluno B", null);
        var going = TripUserEntity.builder().student(student).institution(institution).going(true).return_(false).build();
        when(repository.findAllByTripId(trip.getId())).thenReturn(List.of(going, going,
            TripUserEntity.builder().student(returning).institution(institution).going(false).return_(true).build(),
            TripUserEntity.builder().student(student).institution(other).build(), TripUserEntity.builder().build()));
        assertEquals(new InstitutionArrivalNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(), institution.getId(), institution.getName(), false, null, List.of(recipient(student))), factory.institutionArrival(trip, institution, false));
        assertEquals(new InstitutionArrivalNotificationEvent(trip.getId(), trip.getPrefectureId(), trip.getName(), institution.getId(), institution.getName(), true, null, List.of(recipient(returning))), factory.institutionArrival(trip, institution, true));
        verify(repository, times(2)).findAllByTripId(trip.getId());
    }
}
