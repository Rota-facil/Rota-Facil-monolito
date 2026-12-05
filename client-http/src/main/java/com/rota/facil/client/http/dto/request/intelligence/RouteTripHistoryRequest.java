package com.rota.facil.client.http.dto.request.intelligence;

import java.util.List;

public record RouteTripHistoryRequest(
        List<String> requestedInstitutionsPassed,
        List<String> actualInstitutionsPassed,
        List<RouteTripStatusRequest> status,
        String tripStatus,
        String cancellationReason
) {}
