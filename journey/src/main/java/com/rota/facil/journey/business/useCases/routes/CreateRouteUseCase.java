package com.rota.facil.journey.business.useCases.routes;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.journey.business.helpers.routes.CreateRouteRecurringHelper;
import com.rota.facil.journey.business.helpers.trips.GeneratePathTripNearestNeighborHelper;
import com.rota.facil.journey.domain.DaysOfWeek;
import com.rota.facil.journey.http.dto.request.routes.CreateBoardPointRouteRequest;
import com.rota.facil.journey.http.dto.request.routes.CreateInstitutionRouteRequest;
import com.rota.facil.journey.http.dto.request.routes.CreateRouteRequest;
import com.rota.facil.journey.http.dto.response.routes.RouteResponse;
import com.rota.facil.journey.persistence.entities.*;
import com.rota.facil.journey.persistence.mappers.RouteMapper;
import com.rota.facil.journey.persistence.repositories.RouteRecurringRepository;
import com.rota.facil.journey.persistence.repositories.RouteRepository;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import com.rota.facil.places.persistence.repositories.BoardPointRepository;
import com.rota.facil.places.persistence.repositories.InstitutionRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import com.rota.facil.places.http.exceptions.BoardPointNotFoundException;
import com.rota.facil.places.http.exceptions.InstitutionNotFoundException;
import com.rota.facil.vehicles.persistence.entities.VehicleEntity;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@UseCase
@RequiredArgsConstructor
public class CreateRouteUseCase {
    private final CreateRouteRecurringHelper createRouteRecurringHelper;
    private final GeneratePathTripNearestNeighborHelper generatePathTripNearestNeighborHelper;
    private final TripRepository tripRepository;
    private final RouteRepository routeRepository;
    private final RouteRecurringRepository routeRecurringRepository;
    private final InstitutionRepository institutionRepository;
    private final BoardPointRepository boardPointRepository;
    private final RouteMapper routeMapper;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

    public RouteResponse execute(UserEntity currentUser, CreateRouteRequest request) {
        RouteEntity preSaved = this.routeMapper.map(request);
        preSaved.setPrefectureId(currentUser.getPrefecture().getId());


        List<InstitutionEntity> institutionsFound = this.findAllInstitutions(request.institutions().stream().map(CreateInstitutionRouteRequest::institutionId).toList());
        List<BoardPointEntity> boardPointsFound = this.findAllBoardPoints(request.boardPoints().stream().map(CreateBoardPointRouteRequest::boardPointId).toList());

        this.setInstitutions(preSaved, institutionsFound, request.institutions());
        this.setBoardPoints(preSaved, boardPointsFound, request.boardPoints());

        RouteEntity saved = this.routeRepository.save(preSaved);

        this.createRouteRecurringHelper.execute(saved, request.vehicles());

        if (saved.getDaysOfWeek().contains(DaysOfWeek.getFromValueDay(LocalDate.now().getDayOfWeek().getValue()))) this.createTrips(saved);

        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "CREATE", "ROUTE", saved.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "criou a rota", saved.getName(), saved.getId()), java.util.Map.of(), AuditDetails.snapshot("name", saved.getName(), "active", saved.getActive()),
                java.util.List.of("name", "active")
        ));

        return this.routeMapper.map(saved);
    }

    private void createTrips(RouteEntity saved) {
        List<VehicleEntity> vehiclesFound = this.routeRecurringRepository.findAllVehiclesByRouteId(saved.getId());

        List<TripEntity> createdTrips = new ArrayList<>();

        for (VehicleEntity vehicleEntity : vehiclesFound) {
            TripEntity newTrip = TripEntity.builder()
                    .route(saved)
                    .name(saved.getName())
                    .prefectureId(saved.getPrefectureId())
                    .vehicle(vehicleEntity)
                    .build();

            newTrip.setTripStatus(List.of(
                TripStatusEntity.builder()
                .trip(newTrip)
                .build())
            );

            createdTrips.add(newTrip);
        }

        this.tripRepository.saveAll(createdTrips);
    }

    public List<InstitutionEntity> findAllInstitutions(List<UUID> institutionsId) {
        List<InstitutionEntity> institutionsFound = this.institutionRepository.findAllById(institutionsId);

        if (institutionsFound.size() != institutionsId.size()) throw new InstitutionNotFoundException("Uma das instituições selecionadas não foi encontrada");
        return institutionsFound;
    }

    public List<BoardPointEntity> findAllBoardPoints(List<UUID> boardPointsId) {
        List<BoardPointEntity> boardPointsFound = this.boardPointRepository.findAllById(boardPointsId);

        if (boardPointsFound.size() != boardPointsId.size()) throw new BoardPointNotFoundException("Um dos pontos de embarque selecionados não foi encontrado");
        return boardPointsFound;
    }

    public void setInstitutions(RouteEntity route, List<InstitutionEntity> institutions, List<CreateInstitutionRouteRequest> request) {
        List<UUID> institutionsId = institutions.stream().map(InstitutionEntity::getId).toList();
        Map<UUID, InstitutionEntity> uuidInstitutionEntityMap = institutions.stream().collect(Collectors.toMap(InstitutionEntity::getId, institution -> institution));
        Map<UUID, CreateInstitutionRouteRequest> uuidCreateInstitutionRouteRequestDTOMap = request.stream().collect(Collectors.toMap(CreateInstitutionRouteRequest::institutionId, institution -> institution));

        route.setInstitutions(new ArrayList<>());

        for (UUID institutionId : institutionsId) {
            route.getInstitutions().add(
                    InstitutionRouteEntity.builder()
                            .institutionTimeGoing(uuidCreateInstitutionRouteRequestDTOMap.get(institutionId).institutionGoing())
                            .institutionTimeFinish(uuidCreateInstitutionRouteRequestDTOMap.get(institutionId).institutionFinish())
                            .institution(uuidInstitutionEntityMap.get(institutionId))
                            .route(route)
                            .build()
            );
        }

    }

    public void setBoardPoints(RouteEntity route, List<BoardPointEntity> boardPoints, List<CreateBoardPointRouteRequest> request) {
        List<UUID> boardPointsId = boardPoints.stream().map(BoardPointEntity::getId).toList();
        Map<UUID, BoardPointEntity> uuidBoardPointEntityMap = boardPoints.stream().collect(Collectors.toMap(BoardPointEntity::getId, boardPoint -> boardPoint));
        Map<UUID, CreateBoardPointRouteRequest> uuidCreateBoardPointRouteRequestDTOMap = request.stream().collect(Collectors.toMap(CreateBoardPointRouteRequest::boardPointId, boardPoint -> boardPoint));

        route.setBoardPoints(new ArrayList<>());

        for (UUID boardPointId : boardPointsId) {
            route.getBoardPoints().add(
                    BoardPointRouteEntity.builder()
                            .boardTimeGoing(uuidCreateBoardPointRouteRequestDTOMap.get(boardPointId).boardTimeGoing())
                            .boardTimeFinish(uuidCreateBoardPointRouteRequestDTOMap.get(boardPointId).boardTimeFinish())
                            .boardPoint(uuidBoardPointEntityMap.get(boardPointId))
                            .route(route)
                            .build()
            );
        }
    }
}
