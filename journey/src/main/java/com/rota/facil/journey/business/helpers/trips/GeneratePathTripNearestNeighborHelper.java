package com.rota.facil.journey.business.helpers.trips;

import com.rota.facil.client.http.controllers.OSRMHttpClient;
import com.rota.facil.journey.business.helpers.NormalizeCoordinatesHelper;
import com.rota.facil.journey.domain.TripOrientation;
import com.rota.facil.journey.http.exceptions.TripPathCalculationException;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

@Component
@RequiredArgsConstructor
public class GeneratePathTripNearestNeighborHelper {
    private final NormalizeCoordinatesHelper normalizeCoordinatesHelper;
    private final OSRMHttpClient osrmHttpClient;

    public void execute(List<InstitutionEntity> institutions, List<BoardPointEntity> boardPoints,
                        TripEntity trip, TripOrientation orientation) {
        if (institutions.isEmpty() || boardPoints.isEmpty()) {
            throw new TripPathCalculationException("O trecho precisa ter instituição e ponto de embarque para os alunos inscritos");
        }
        validateCoordinate(trip.getLongitude(), trip.getLatitude());
        boardPoints.forEach(place -> validateCoordinate(place.getLongitude(), place.getLatitude()));
        institutions.forEach(place -> validateCoordinate(place.getLongitude(), place.getLatitude()));

        var table = osrmHttpClient.fetchDijkstraTable(normalizeCoordinatesHelper.execute(boardPoints, institutions, trip));
        if (table == null || !"Ok".equals(table.code())) {
            throw new TripPathCalculationException("Não foi possível consultar as distâncias do percurso");
        }
        var vertices = new ArrayList<Integer>();
        double distance = execute(table.distances(), boardPoints.size(), institutions.size(), orientation, vertices);
        var coordinates = new StringJoiner(";");
        var names = new StringJoiner(" -> ");
        coordinates.add(trip.getLongitude() + "," + trip.getLatitude());
        for (int index : vertices.subList(1, vertices.size())) {
            if (index <= boardPoints.size()) {
                var place = boardPoints.get(index - 1);
                coordinates.add(place.getLongitude() + "," + place.getLatitude());
                names.add(place.getName());
            } else {
                var place = institutions.get(index - boardPoints.size() - 1);
                coordinates.add(place.getLongitude() + "," + place.getLatitude());
                names.add(place.getName());
            }
        }
        var response = osrmHttpClient.fetchWayPointsGeometries(coordinates.toString());
        if (response == null || !"Ok".equals(response.code()) || response.routes() == null || response.routes().isEmpty()) {
            throw new TripPathCalculationException("Não foi possível obter o percurso pelas vias");
        }
        var route = response.routes().getFirst();
        if (route == null || route.geometry() == null || route.geometry().coordinates() == null
                || route.geometry().coordinates().length < 2 || !Double.isFinite(route.duration()) || route.duration() < 0) {
            throw new TripPathCalculationException("O serviço de mapas retornou um percurso inválido");
        }
        for (double[] point : route.geometry().coordinates()) {
            if (point == null || point.length != 2) throw new TripPathCalculationException("Coordenada inválida no percurso");
            validateCoordinate(point[0], point[1]);
        }
        // Só publica o novo percurso na entidade depois de validar toda a resposta.
        trip.setDistanceTravelEstimated(distance / 1000);
        trip.setDurationEstimated(route.duration() / 3600);
        trip.setWayPointSequence(names.toString());
        trip.setPath(route.geometry().coordinates());
    }

    public double execute(double[][] distances, int boardPoints, int institutions,
                          TripOrientation orientation, List<Integer> vertices) {
        int size = boardPoints + institutions + 1;
        if (orientation == null || boardPoints < 0 || institutions < 0 || size <= 1
                || distances == null || distances.length != size) {
            throw new TripPathCalculationException("Matriz de distâncias incompatível com as paradas do trecho");
        }
        for (double[] row : distances) {
            if (row == null || row.length != size) throw new TripPathCalculationException("Matriz de distâncias incompleta");
            for (double value : row) {
                if (Double.isNaN(value) || value < 0) throw new TripPathCalculationException("Distância inválida no percurso");
            }
        }
        boolean[] visited = new boolean[size];
        var path = new ArrayList<Integer>();
        path.add(0);
        visited[0] = true;
        int[][] groups = orientation == TripOrientation.GOING
                ? new int[][]{{1, boardPoints + 1}, {boardPoints + 1, size}}
                : new int[][]{{boardPoints + 1, size}, {1, boardPoints + 1}};
        double totalDistance = 0;
        int current = 0;
        for (int[] group : groups) {
            for (int count = group[0]; count < group[1]; count++) {
                int nearest = -1;
                double minDistance = Double.POSITIVE_INFINITY;
                for (int candidate = group[0]; candidate < group[1]; candidate++) {
                    if (!visited[candidate] && distances[current][candidate] < minDistance) {
                        nearest = candidate;
                        minDistance = distances[current][candidate];
                    }
                }
                if (nearest == -1) throw new TripPathCalculationException("Não há ligação viária para a próxima parada do trecho");
                totalDistance += minDistance;
                visited[nearest] = true;
                current = nearest;
                path.add(current);
            }
        }
        if (!Double.isFinite(totalDistance)) throw new TripPathCalculationException("Distância total inválida");
        vertices.clear();
        vertices.addAll(path);
        return totalDistance;
    }

    private void validateCoordinate(Double longitude, Double latitude) {
        if (longitude == null || latitude == null || !Double.isFinite(longitude) || !Double.isFinite(latitude)
                || longitude < -180 || longitude > 180 || latitude < -90 || latitude > 90) {
            throw new TripPathCalculationException("Coordenadas inválidas para calcular o percurso");
        }
    }
}
