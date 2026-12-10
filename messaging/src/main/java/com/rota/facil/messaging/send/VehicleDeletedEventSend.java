package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.VehicleDeletedEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class VehicleDeletedEventSend {
    private final RabbitEventPublisher publisher;

    public VehicleDeletedEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(VehicleDeletedEvent event) {
        publisher.publish(RabbitEventType.VEHICLE_DELETED, event);
    }
}
