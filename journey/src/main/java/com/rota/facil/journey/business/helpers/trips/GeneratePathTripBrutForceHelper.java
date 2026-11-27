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
public class GeneratePathTripBrutForceHelper {
    private final NormalizeCoordinatesHelper normalizeCoordinatesHelper;
    private final OSRMHttpClient osrmHttpClient;

    public void execute(List<InstitutionEntity> institutionsFound, List<BoardPointEntity> boardPointsFound, TripEntity trip) {

        double[][] distances = this.osrmHttpClient
                .fetchDijkstraTable(
                        this.normalizeCoordinatesHelper.execute(
                                boardPointsFound,
                                institutionsFound,
                                trip
                        )
                )
                .distances();

        int institutions = institutionsFound.size();
        int boardPoints = boardPointsFound.size();

        Map<Integer, Object> pathWayPointsMap = new HashMap<>();

        pathWayPointsMap.put(0, trip.getVehicle());

        StringJoiner pathWayPointsCoordinates = new StringJoiner(";");

        pathWayPointsCoordinates.add(
                trip.getLongitude() + "," + trip.getLatitude()
        );

        for (int i = 0; i < boardPoints; i++) {
            pathWayPointsMap.put(
                    i + 1,
                    boardPointsFound.get(i)
            );
        }

        for (int i = 0; i < institutions; i++) {
            pathWayPointsMap.put(
                    i + boardPoints + 1,
                    institutionsFound.get(i)
            );
        }

        // Execute brute force algorithm
        RouteResult result = this.execute(
                distances,
                boardPoints,
                institutions
        );

        double totalDistance = result.totalDistance();
        int[] bestPath = result.path();

        StringJoiner wayPointSequence = new StringJoiner(" -> ");

        for (int i = 1; i < bestPath.length; i++) {

            Object wayPoint = pathWayPointsMap.get(bestPath[i]);

            if (wayPoint instanceof InstitutionEntity institution) {

                wayPointSequence.add(institution.getName());

                pathWayPointsCoordinates.add(
                        institution.getLongitude() + "," +
                                institution.getLatitude()
                );
            }

            if (wayPoint instanceof BoardPointEntity boardPoint) {

                wayPointSequence.add(boardPoint.getName());

                pathWayPointsCoordinates.add(
                        boardPoint.getLongitude() + "," +
                                boardPoint.getLatitude()
                );
            }
        }

        WayPointsGeometriesOSRMResponse response =
                this.osrmHttpClient.fetchWayPointsGeometries(
                        pathWayPointsCoordinates.toString()
                );

        double[][] wayPoints = response
                .routes()
                .getFirst()
                .geometry()
                .coordinates();

        double duration = response
                .routes()
                .getFirst()
                .duration();

        trip.setDistanceTravelEstimated(totalDistance / 1000);
        trip.setWayPointSequence(wayPointSequence.toString());
        trip.setPath(wayPoints);
        trip.setDurationEstimated(duration / 3600);
    }

    public RouteResult execute(
            double[][] distances,
            int boardPoints,
            int institutions
    ) {

        if (distances.length != boardPoints + institutions + 1) {
            throw new IllegalArgumentException(
                    "Invalid distance matrix size"
            );
        }

        int[] points = IntStream
                .range(0, distances.length)
                .toArray();

        Map<Double, int[]> pathsByDistance = new HashMap<>();

        this.permute(
                points,
                1,
                boardPoints + 1,
                distances,
                pathsByDistance
        );

        double minDistance = Collections.min(
                pathsByDistance.keySet()
        );

        int[] bestPath = pathsByDistance.get(minDistance);

        return new RouteResult(minDistance, bestPath);
    }

    private void permute(
            int[] points,
            int position,
            int endExclusive,
            double[][] distances,
            Map<Double, int[]> pathsByDistance
    ) {

        if (position == endExclusive) {

            // All groups have been permuted.
            if (endExclusive == points.length) {

                double totalDistance = this.calculateDistance(
                        points,
                        distances
                );

                pathsByDistance.put(
                        totalDistance,
                        points.clone()
                );

                return;
            }

            // Start permuting the next group.
            this.permute(
                    points,
                    endExclusive,
                    points.length,
                    distances,
                    pathsByDistance
            );

            return;
        }

        for (int i = position; i < endExclusive; i++) {

            this.swap(points, position, i);

            this.permute(
                    points,
                    position + 1,
                    endExclusive,
                    distances,
                    pathsByDistance
            );

            this.swap(points, position, i);
        }
    }

    private double calculateDistance(
            int[] points,
            double[][] distances
    ) {

        double totalDistance = 0.0;

        for (int i = 0; i < points.length - 1; i++) {

            int currentPoint = points[i];
            int nextPoint = points[i + 1];

            totalDistance += distances[currentPoint][nextPoint];
        }

        return totalDistance;
    }

    private void swap(
            int[] points,
            int firstIndex,
            int secondIndex
    ) {

        int temp = points[firstIndex];

        points[firstIndex] = points[secondIndex];
        points[secondIndex] = temp;
    }

    public record RouteResult(
            double totalDistance,
            int[] path
    ) {}
}