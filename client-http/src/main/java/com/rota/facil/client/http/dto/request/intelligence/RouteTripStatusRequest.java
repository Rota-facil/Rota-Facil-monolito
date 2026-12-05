package com.rota.facil.client.http.dto.request.intelligence;

import java.time.LocalDateTime;

public record RouteTripStatusRequest(
        String progress,
        String delay,
        LocalDateTime eventOccurred
) {}
