package com.rota.facil.journey.spring.events;

import com.rota.facil.messaging.config.RabbitQueues;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.rota.facil.journey.persistence.repositories.RouteRepository;
import com.rota.facil.journey.persistence.repositories.TripRepository;
import com.rota.facil.messaging.events.internal.PrefectureDeactivatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PrefectureDeactivatedJourneyEventListener {
    private final RouteRepository routeRepository;
    private final TripRepository tripRepository;

    @RabbitListener(queues = RabbitQueues.JOURNEY_PREFECTURE_DEACTIVATED)
    public void execute(PrefectureDeactivatedEvent event) {
        routeRepository.deactivateAllByPrefectureId(event.prefectureId());
        tripRepository.cancelAllPendingByPrefectureId(
                event.prefectureId(),
                "Viagem cancelada devido à desativação da prefeitura"
        );
    }
}
