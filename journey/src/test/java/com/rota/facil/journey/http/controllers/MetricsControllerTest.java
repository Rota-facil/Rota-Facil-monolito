package com.rota.facil.journey.http.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.rota.facil.journey.business.useCases.metrics.FetchMetricsUseCase;
import com.rota.facil.journey.http.dto.response.metrics.MetricResponse;
import com.rota.facil.users.persistence.entities.UserEntity;

@ExtendWith(MockitoExtension.class)
class MetricsControllerTest {
    @Mock FetchMetricsUseCase fetchMetricsUseCase;
    @InjectMocks MetricsController controller;
    @Test void shouldReturnMetrics() {
        UserEntity user = UserEntity.builder().id(UUID.randomUUID()).build();
        MetricResponse expected = new MetricResponse(1,2,3,4,5,6,7,8.5,9,10,11,12,13);
        when(fetchMetricsUseCase.execute(user)).thenReturn(expected);
        assertEquals(expected, controller.fetch(user));
        verify(fetchMetricsUseCase).execute(user);
    }
    @Test void shouldPropagateFailure() {
        UserEntity user = UserEntity.builder().id(UUID.randomUUID()).build();
        IllegalStateException failure = new IllegalStateException("Falha nas metricas");
        when(fetchMetricsUseCase.execute(user)).thenThrow(failure);
        assertSame(failure, assertThrows(IllegalStateException.class, () -> controller.fetch(user)));
        verify(fetchMetricsUseCase).execute(user);
    }
}
