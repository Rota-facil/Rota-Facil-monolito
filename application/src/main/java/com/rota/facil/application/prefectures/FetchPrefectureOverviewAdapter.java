package com.rota.facil.application.prefectures;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.journey.persistence.repositories.RouteRepository;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.places.persistence.repositories.BoardPointRepository;
import com.rota.facil.places.persistence.repositories.InstitutionRepository;
import com.rota.facil.prefectures.domain.intermodule.ports.overview.FetchPrefectureOverviewPort;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;

import java.util.UUID;

@UseCase
public class FetchPrefectureOverviewAdapter implements FetchPrefectureOverviewPort {
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final RouteRepository routeRepository;
    private final TripRepository tripRepository;
    private final InstitutionRepository institutionRepository;
    private final BoardPointRepository boardPointRepository;

    public FetchPrefectureOverviewAdapter(
            UserRepository userRepository,
            VehicleRepository vehicleRepository,
            RouteRepository routeRepository,
            TripRepository tripRepository,
            InstitutionRepository institutionRepository,
            BoardPointRepository boardPointRepository
    ) {
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.routeRepository = routeRepository;
        this.tripRepository = tripRepository;
        this.institutionRepository = institutionRepository;
        this.boardPointRepository = boardPointRepository;
    }

    @Override
    public PrefectureOverviewData execute(UUID prefectureId) {
        return new PrefectureOverviewData(
                userRepository.countByPrefectureIdAndActiveTrue(prefectureId),
                userRepository.countByPrefectureIdAndRoleAndActiveTrue(prefectureId, Role.STUDENT),
                userRepository.countByPrefectureIdAndRoleAndActiveTrue(prefectureId, Role.DRIVER),
                vehicleRepository.countByPrefectureIdAndActiveTrue(prefectureId),
                routeRepository.countByPrefectureIdAndActiveTrue(prefectureId),
                tripRepository.countByPrefectureIdAndActiveTrue(prefectureId),
                institutionRepository.countByPrefectureIdAndActiveTrue(prefectureId),
                boardPointRepository.countByPrefectureIdAndActiveTrue(prefectureId)
        );
    }
}
