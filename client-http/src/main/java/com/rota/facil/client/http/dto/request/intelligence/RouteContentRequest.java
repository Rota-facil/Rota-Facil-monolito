package com.rota.facil.client.http.dto.request.intelligence;

import java.time.LocalTime;
import java.util.List;

public record RouteContentRequest(
        LocalTime expectedGoing,
        LocalTime expectedGoingFinish,
        LocalTime expectedReturn,
        LocalTime expectedReturnFinish,
        String shift,
        List<String> recurringDays,
        List<String> routeInstitutions,
        List<RouteTripHistoryRequest> tripHistory
) {}
