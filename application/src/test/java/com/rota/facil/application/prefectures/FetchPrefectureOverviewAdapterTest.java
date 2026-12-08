package com.rota.facil.application.prefectures;

import com.rota.facil.journey.persistence.repositories.RouteRepository;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.places.persistence.repositories.BoardPointRepository;
import com.rota.facil.places.persistence.repositories.InstitutionRepository;
import com.rota.facil.prefectures.domain.intermodule.ports.overview.FetchPrefectureOverviewPort.PrefectureOverviewData;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FetchPrefectureOverviewAdapterTest {
    @Mock UserRepository userRepository;
    @Mock VehicleRepository vehicleRepository;
    @Mock RouteRepository routeRepository;
    @Mock TripRepository tripRepository;
    @Mock InstitutionRepository institutionRepository;
    @Mock BoardPointRepository boardPointRepository;
    @InjectMocks FetchPrefectureOverviewAdapter adapter;

    @Test
    void shouldAggregateActiveCountsForRequestedPrefecture() {
        UUID id = UUID.randomUUID();
        when(userRepository.countByPrefectureIdAndActiveTrue(id)).thenReturn(30L);
        when(userRepository.countByPrefectureIdAndRoleAndActiveTrue(id, Role.STUDENT)).thenReturn(20L);
        when(userRepository.countByPrefectureIdAndRoleAndActiveTrue(id, Role.DRIVER)).thenReturn(5L);
        when(vehicleRepository.countByPrefectureIdAndActiveTrue(id)).thenReturn(4L);
        when(routeRepository.countByPrefectureIdAndActiveTrue(id)).thenReturn(3L);
        when(tripRepository.countByPrefectureIdAndActiveTrue(id)).thenReturn(2L);
        when(institutionRepository.countByPrefectureIdAndActiveTrue(id)).thenReturn(6L);
        when(boardPointRepository.countByPrefectureIdAndActiveTrue(id)).thenReturn(7L);
        assertEquals(new PrefectureOverviewData(30, 20, 5, 4, 3, 2, 6, 7), adapter.execute(id));
        verifyCounts(id);
    }

    @Test
    void shouldReturnZeroCountsForEmptyPrefecture() {
        UUID id = UUID.randomUUID();
        assertEquals(new PrefectureOverviewData(0, 0, 0, 0, 0, 0, 0, 0), adapter.execute(id));
        verifyCounts(id);
    }

    @Test
    void shouldPropagateRepositoryFailure() {
        UUID id = UUID.randomUUID();
        IllegalStateException failure = new IllegalStateException("Repository unavailable");
        when(userRepository.countByPrefectureIdAndActiveTrue(id)).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> adapter.execute(id)));
        verify(userRepository).countByPrefectureIdAndActiveTrue(id);
        verifyNoMoreInteractions(userRepository);
        verifyNoInteractions(vehicleRepository, routeRepository, tripRepository, institutionRepository, boardPointRepository);
    }

    private void verifyCounts(UUID id) {
        verify(userRepository).countByPrefectureIdAndActiveTrue(id);
        verify(userRepository).countByPrefectureIdAndRoleAndActiveTrue(id, Role.STUDENT);
        verify(userRepository).countByPrefectureIdAndRoleAndActiveTrue(id, Role.DRIVER);
        verify(vehicleRepository).countByPrefectureIdAndActiveTrue(id);
        verify(routeRepository).countByPrefectureIdAndActiveTrue(id);
        verify(tripRepository).countByPrefectureIdAndActiveTrue(id);
        verify(institutionRepository).countByPrefectureIdAndActiveTrue(id);
        verify(boardPointRepository).countByPrefectureIdAndActiveTrue(id);
        verifyNoMoreInteractions(userRepository, vehicleRepository, routeRepository, tripRepository, institutionRepository, boardPointRepository);
    }
}
