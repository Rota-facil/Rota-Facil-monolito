package com.rota.facil.vehicles.spring.events;

import com.rota.facil.messaging.config.RabbitQueues;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.rota.facil.messaging.events.internal.PrefectureDeactivatedEvent;
import com.rota.facil.vehicles.persistence.repositories.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PrefectureDeactivatedVehicleEventListener {
    private final VehicleRepository vehicleRepository;

    @RabbitListener(queues = RabbitQueues.VEHICLES_PREFECTURE_DEACTIVATED)
    public void execute(PrefectureDeactivatedEvent event) {
        vehicleRepository.deactivateAllByPrefectureId(event.prefectureId());
    }
}
