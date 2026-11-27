package com.rota.facil.journey.business.helpers.trips;

import com.rota.facil.client.http.controllers.OSRMHttpClient;
import com.rota.facil.client.http.dto.response.osrm.WayPointsGeometriesOSRMResponse;
import com.rota.facil.journey.business.helpers.NormalizeCoordinatesHelper;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.IntStream;

@Component
@RequiredArgsConstructor
public class GeneratePathTripNearestNeighborHelper {
    private final NormalizeCoordinatesHelper normalizeCoordinatesHelper;
    private final OSRMHttpClient osrmHttpClient;

    public void execute(List<InstitutionEntity> institutionsFound, List<BoardPointEntity> boardPointsFound, TripEntity trip) {
        double[][] distances = this.osrmHttpClient.fetchDijkstraTable(this.normalizeCoordinatesHelper.execute(boardPointsFound, institutionsFound, trip))
                .distances();

        int institutions = institutionsFound.size();
        int boardPoints = boardPointsFound.size();

        List<Integer> boardPointsInstitutionsVertice = new ArrayList<>();
        boardPointsInstitutionsVertice.add(0);

        Map<Integer, Object> pathWayPointsMap = new HashMap<>();
        pathWayPointsMap.put(0, trip.getVehicle());

        StringBuilder pathWayPointsCoordinates = new StringBuilder(trip.getLongitude() + "," + trip.getLatitude() + ";");

        for (int i=0 ; i<boardPoints ; i++) pathWayPointsMap.put(i+1, boardPointsFound.get(i));
        for (int i=0 ; i<institutions ; i++) pathWayPointsMap.put(i+boardPoints+1, institutionsFound.get(i));

        double totalDistance = this.execute(distances, boardPoints, institutions, boardPointsInstitutionsVertice);
        trip.setDistanceTravelEstimated((totalDistance / 1000));

        StringBuilder wayPointSequence = new StringBuilder();

        for (int i=0 ; i<boardPointsInstitutionsVertice.size() ; i ++) {
            Object wayPoint = pathWayPointsMap.get(boardPointsInstitutionsVertice.get(i));
            if (wayPoint instanceof InstitutionEntity institution) {
                wayPointSequence.append(institution.getName()).append(" -> ");
                pathWayPointsCoordinates.append(institution.getLongitude()).append(",").append(institution.getLatitude());
                pathWayPointsCoordinates.append(";");

            }
            if (wayPoint instanceof BoardPointEntity boardPoint) {
                wayPointSequence.append(boardPoint.getName()).append(" -> ");
                pathWayPointsCoordinates.append(boardPoint.getLongitude()).append(",").append(boardPoint.getLatitude());
                pathWayPointsCoordinates.append(";");
            }
        }

        trip.setWayPointSequence(
                wayPointSequence
                        .substring(0, wayPointSequence.length()-1)
        );


        WayPointsGeometriesOSRMResponse response = this.osrmHttpClient.fetchWayPointsGeometries(
                        pathWayPointsCoordinates.substring(0, pathWayPointsCoordinates.length()-1
        ));

        double[][] wayPoints = response
                .routes()
                .getFirst()
                .geometry()
                .coordinates();

        double duration = response
                .routes()
                .getFirst()
                .duration();

        trip.setPath(wayPoints);
        trip.setDurationEstimated(duration /3600);
    }

    public double execute(double[][] distances, int boardPoints, int institutions, List<Integer> boardPointsInstitutionsVertice) {
        boolean[] visited = new boolean[distances.length];

        double sumDistances = 0.0;

        int currentPoint = 0;

        visited[0] = true;

        // Search for board points
        int visitedBoardPoints = 0;

        while (visitedBoardPoints < boardPoints) {

            double minDistance = Double.POSITIVE_INFINITY;
            int nearestPoint = -1;

            for (int i = 1; i <= boardPoints; i++) {

                if (!visited[i] && distances[currentPoint][i] < minDistance) {
                    minDistance = distances[currentPoint][i];
                    nearestPoint = i;
                }
            }

            sumDistances += minDistance;
            currentPoint = nearestPoint;

            boardPointsInstitutionsVertice.add(currentPoint);

            visited[nearestPoint] = true;
            visitedBoardPoints++;
        }

        // Search for institutions
        int visitedInstitutions = 0;

        while (visitedInstitutions < institutions) {

            double minDistance = Double.POSITIVE_INFINITY;
            int nearestPoint = -1;

            for (int i = boardPoints + 1; i < distances.length; i++) {

                if (!visited[i] && distances[currentPoint][i] < minDistance) {
                    minDistance = distances[currentPoint][i];
                    nearestPoint = i;
                }
            }

            sumDistances += minDistance;
            currentPoint = nearestPoint;
            boardPointsInstitutionsVertice.add(currentPoint);

            visited[nearestPoint] = true;
            visitedInstitutions++;
        }

        return sumDistances;
    }
}