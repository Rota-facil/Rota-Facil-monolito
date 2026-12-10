package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.messaging.send.StudentJoinedTripNotificationEventSend;
import com.rota.facil.journey.domain.Progress;
import com.rota.facil.journey.http.exceptions.*;
import com.rota.facil.journey.http.dto.request.trips.JoinInTripRequest;
import com.rota.facil.journey.http.dto.response.trips.TripUserResponse;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.entities.TripUserEntity;
import com.rota.facil.journey.persistence.mappers.TripUserMapper;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.journey.persistence.repositories.TripUserRepository;
import com.rota.facil.places.http.exceptions.BoardPointNotFoundException;
import com.rota.facil.places.http.exceptions.InstitutionNotFoundException;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.messaging.events.internal.NotificationRecipient;
import com.rota.facil.journey.business.helpers.trips.TripNotificationEventFactory;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class JoinInTripUseCase {
    private final TripRepository tripRepository;
    private final TripUserRepository tripUserRepository;
    private final TripUserMapper tripUserMapper;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;
    private final StudentJoinedTripNotificationEventSend studentJoinedTripNotificationEventSend;
    private final TripNotificationEventFactory tripNotificationEventFactory;

    @Transactional
    public TripUserResponse execute(UUID tripId, UserEntity currentUser, JoinInTripRequest request) {
        if (!request.going() && !request.return_()) throw new InvalidTripGoingReturnException();
        TripEntity tripFound = this.tripRepository.findByIdAndPrefectureIdForUpdate(tripId, currentUser.getPrefecture().getId())
                .orElseThrow(TripNotFoundException::new);

        if (this.tripUserRepository.findByTripIdAndUserId(tripId, currentUser.getId()).isPresent()) throw new StudentAlreadyInTripException();

        VehicleEntity vehicle = tripFound.getVehicle();

        if (request.going() && (tripFound.getActualStatus().equals(Progress.STARTED) || tripFound.getActualStatus().equals(Progress.STARTED_FINISHED)))
            throw new NotAllowedJoinTripException("Não é possível selecionar a ida pois a viagem já começou");

        if (request.return_() && (tripFound.getActualStatus().equals(Progress.RETURN_STARTED) || tripFound.getActualStatus().equals(Progress.RETURN_FINISHED)))
            throw new NotAllowedJoinTripException("Não é possível selecionara a volta pois a viagem já iniciou a volta");

        long studentsToGoTrip = this.tripUserRepository.countStudentsToGoTrip(
                tripId,
                request.going(),
                request.return_()
        ) + 1L;

        if (studentsToGoTrip >= vehicle.getCapacity()) throw new MaxCapacityLimitedException();


        BoardPointEntity boardPointFound  = this.tripRepository.findBoardPointByIdAndBoardPointId(tripId, request.boardPointId())
                        .orElseThrow(BoardPointNotFoundException::new);

        InstitutionEntity institutionFound = this.tripRepository.findInstitutionByIdAndInstitutionId(tripId, request.institutionId())
                        .orElseThrow(InstitutionNotFoundException::new);

        TripUserEntity userJoinInTrip = TripUserEntity.builder()
                .student(currentUser)
                .going(request.going())
                .return_(request.return_())
                .trip(tripFound)
                .institution(institutionFound)
                .boardPoint(boardPointFound)
                .build();


        tripFound.increaseStudents();
        this.tripRepository.save(tripFound);

        TripUserEntity savedTripUser = this.tripUserRepository.save(userJoinInTrip);
        studentJoinedTripNotificationEventSend.execute(this.tripNotificationEventFactory.studentJoined(
                tripFound, new NotificationRecipient(currentUser.getId(), currentUser.getName())));
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "STUDENT_JOINED_TRIP", "TRIP", tripFound.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "entrou na viagem", tripFound.getName(), tripFound.getId()), java.util.Map.of(),
                java.util.Map.of("going", request.going(), "return", request.return_()),
                java.util.List.of("going", "return")
        ));
        return this.tripUserMapper.map(savedTripUser);
    }
}
