package com.rota.facil.journey.business.helpers;

import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.StringJoiner;

@Component
public class NormalizeCoordinatesHelper {

    public String execute(
            List<BoardPointEntity> boardPointsToBeVisitInGoing,
            List<InstitutionEntity> institutionsToBeVisitInGoing,
            TripEntity trip
    ) {

        StringJoiner coordinates = new StringJoiner(";");

        coordinates.add(
                trip.getLongitude() + "," + trip.getLatitude()
        );

        boardPointsToBeVisitInGoing.forEach(boardPoint ->
                coordinates.add(
                        boardPoint.getLongitude() + "," +
                                boardPoint.getLatitude()
                )
        );

        institutionsToBeVisitInGoing.forEach(institution ->
                coordinates.add(
                        institution.getLongitude() + "," +
                                institution.getLatitude()
                )
        );

        return coordinates.toString();
    }
}