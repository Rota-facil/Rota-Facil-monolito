package com.rota.facil.journey.spring.events;

import com.rota.facil.messaging.config.RabbitQueues;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.rota.facil.journey.persistence.repositories.RouteRecurringRepository;
import com.rota.facil.messaging.events.internal.VehicleDeletedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VehicleDeletedEventListener {
    private final RouteRecurringRepository routeRecurringRepository;

    @RabbitListener(queues = RabbitQueues.JOURNEY_VEHICLE_DELETED)
    public void execute(VehicleDeletedEvent event) {
        this.routeRecurringRepository.deleteAllByVehicleId(event.vehicleId());
    }
}
