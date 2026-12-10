package com.rota.facil.journey.http.dto.response.trips;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record VehicleCoordinateRequest(
        @NotNull Double latitude,
        @NotNull Double longitude
) {
}
