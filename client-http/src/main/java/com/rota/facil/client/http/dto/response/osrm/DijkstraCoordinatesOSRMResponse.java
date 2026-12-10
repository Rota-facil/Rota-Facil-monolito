package com.rota.facil.client.http.dto.response.osrm;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public record DijkstraCoordinatesOSRMResponse(String code, double[][] distances) {
    @JsonCreator
    public static DijkstraCoordinatesOSRMResponse fromJson(
            @JsonProperty("code") String code, @JsonProperty("distances") Double[][] distances) {
        if (distances == null) return new DijkstraCoordinatesOSRMResponse(code, null);
        double[][] matrix = new double[distances.length][];
        for (int row = 0; row < distances.length; row++) {
            if (distances[row] == null) continue;
            matrix[row] = new double[distances[row].length];
            for (int column = 0; column < distances[row].length; column++) {
                Double value = distances[row][column];
                matrix[row][column] = value == null ? Double.POSITIVE_INFINITY : value;
            }
        }
        return new DijkstraCoordinatesOSRMResponse(code, matrix);
    }
}
