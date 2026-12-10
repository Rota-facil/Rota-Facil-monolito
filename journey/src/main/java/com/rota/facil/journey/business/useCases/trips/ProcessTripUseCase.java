package com.rota.facil.journey.business.useCases.trips;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.journey.business.helpers.trips.ProcessBoardPointArrivalHelper;
import com.rota.facil.journey.business.helpers.trips.ProcessInstitutionArrivalHelper;
import com.rota.facil.journey.domain.Progress;
import com.rota.facil.journey.http.exceptions.TripNotFoundException;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class ProcessTripUseCase {
    private final ProcessBoardPointArrivalHelper processBoardPointArrivalHelper;
    private final ProcessInstitutionArrivalHelper processInstitutionArrivalHelper;
    private final TripRepository tripRepository;

    @Transactional
    public void execute(UUID tripId, Double latitude, Double longitude, UserEntity currentUser) {
        var trip = tripRepository.findByIdForUpdate(tripId).orElseThrow(TripNotFoundException::new);
        if (!Objects.equals(trip.getPrefectureId(), currentUser.getPrefecture().getId())
                || (currentUser.getRole() != Role.ADMIN && (currentUser.getRole() != Role.DRIVER
                || !Objects.equals(trip.getVehicle().getDriver().getId(), currentUser.getId())))) {
            throw new TripNotFoundException();
        }

        trip.updateCoordinates(latitude, longitude);
        if (trip.getActualStatus() != Progress.STARTED && trip.getActualStatus() != Progress.RETURN_STARTED) return;
        var institutions = tripRepository.findInstitutionsByIdAndCoordinates(tripId, latitude, longitude);
        var boardPoints = tripRepository.findBoardPointsByIdAndCoordinates(tripId, latitude, longitude);
        LocalDateTime now = LocalDateTime.now();

        // Na ida o destino final é uma instituição; na volta é um ponto de embarque.
        if (trip.getActualStatus() == Progress.STARTED) {
            boardPoints.forEach(point -> processBoardPointArrivalHelper.execute(trip, point, now));
            institutions.forEach(institution -> processInstitutionArrivalHelper.execute(trip, institution, now));
        } else {
            institutions.forEach(institution -> processInstitutionArrivalHelper.execute(trip, institution, now));
            boardPoints.forEach(point -> processBoardPointArrivalHelper.execute(trip, point, now));
        }
    }
}
