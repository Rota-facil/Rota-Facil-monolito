package com.rota.facil.journey.business.useCases.routes;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.client.http.controllers.IntelligenceHttpClient;
import com.rota.facil.client.http.dto.request.intelligence.RouteContentRequest;
import com.rota.facil.client.http.dto.request.intelligence.RouteTripHistoryRequest;
import com.rota.facil.client.http.dto.request.intelligence.RouteTripStatusRequest;
import com.rota.facil.journey.http.dto.response.routes.RouteInterpretationResponse;
import com.rota.facil.journey.http.exceptions.TripNotFoundException;
import com.rota.facil.journey.persistence.entities.RouteEntity;
import com.rota.facil.journey.persistence.entities.RouteInterpretationEntity;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.repositories.RouteInterpretationRepository;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.journey.persistence.repositories.TripUserRepository;
import com.rota.facil.journey.persistence.repositories.InstitutionVisitedRepository;
import com.rota.facil.journey.business.helpers.routes.FindRouteByIdAndPrefectureIdHelper;
import com.rota.facil.journey.persistence.mappers.RouteInterpretationMapper;
import com.rota.facil.users.persistence.entities.UserEntity;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.LinkedHashSet;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class GenerateRouteInterpretationUseCase {
    private final FindRouteByIdAndPrefectureIdHelper findRoute;
    private final TripRepository tripRepository;
    private final TripUserRepository tripUserRepository;
    private final InstitutionVisitedRepository institutionVisitedRepository;
    private final RouteInterpretationRepository interpretationRepository;
    private final IntelligenceHttpClient intelligenceHttpClient;
    private final RouteInterpretationMapper interpretationMapper;

    public RouteInterpretationResponse execute(UUID routeId, UserEntity currentUser) {
        RouteEntity route = findRoute.execute(routeId, currentUser.getPrefecture().getId());

        List<TripEntity> trips = tripRepository.findAllCompletedOrCancelledByRouteIdAndPrefectureId(
                routeId,
                currentUser.getPrefecture().getId()
        );

        if (trips.isEmpty()) {
            throw new TripNotFoundException(
                    "Essa rota ainda não tem viagens finalizadas para gerar uma interpretação"
            );
        }

        List<String> routeInstitutions = route.getInstitutions().stream()
                .map(institution -> institution.getInstitution().getName())
                .toList();

        List<RouteTripHistoryRequest> history = trips.stream()
                .map(trip -> {
                    LinkedHashSet<String> requestedInstitutions = new LinkedHashSet<>();
                    requestedInstitutions.addAll(tripUserRepository
                            .findAllInstitutionsByTripIdOfStudentsGoing(trip.getId())
                            .stream()
                            .map(institution -> institution.getName())
                            .toList());
                    requestedInstitutions.addAll(tripUserRepository
                            .findAllInstitutionsByTripIdOfStudentsReturn(trip.getId())
                            .stream()
                            .map(institution -> institution.getName())
                            .toList());

                    return new RouteTripHistoryRequest(
                            requestedInstitutions.stream().toList(),
                            institutionVisitedRepository.findAllInstitutionsByTripId(trip.getId())
                                    .stream()
                                    .map(institution -> institution.getName())
                                    .toList(),
                            trip.getTripStatus() == null ? List.of() : trip.getTripStatus().stream()
                                    .map(status -> new RouteTripStatusRequest(
                                            status.getProgress().name(),
                                            status.getDelay().name(),
                                            status.getCreatedAt()
                                    ))
                                    .toList(),
                            trip.getActualStatus().name(),
                            trip.getReasonOfCancellation()
                    );
                })
                .toList();

        var intelligenceResponse = intelligenceHttpClient.generateRouteInterpretation(
                new RouteContentRequest(
                        route.getGoing(),
                        route.getGoingFinish(),
                        route.getReturn_(),
                        route.getReturnFinish(),
                        route.getShift().name(),
                        route.getDaysOfWeek().stream().map(Enum::name).toList(),
                        routeInstitutions,
                        history
                )
        );

        RouteInterpretationEntity saved = interpretationRepository.save(
                RouteInterpretationEntity.builder()
                        .route(route)
                        .interpretation(intelligenceResponse.routeInterpretation())
                        .build()
        );

        return interpretationMapper.map(saved);
    }
}
