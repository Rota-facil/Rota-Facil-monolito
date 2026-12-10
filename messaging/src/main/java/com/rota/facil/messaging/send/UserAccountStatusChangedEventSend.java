package com.rota.facil.messaging.send;

import com.rota.facil.messaging.config.RabbitEventType;
import com.rota.facil.messaging.events.internal.UserAccountStatusChangedEvent;
import com.rota.facil.messaging.publisher.RabbitEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class UserAccountStatusChangedEventSend {
    private final RabbitEventPublisher publisher;

    public UserAccountStatusChangedEventSend(RabbitEventPublisher publisher) {
        this.publisher = publisher;
    }

    public void execute(UserAccountStatusChangedEvent event) {
        publisher.publish(RabbitEventType.USER_ACCOUNT_STATUS_CHANGED, event);
    }
}
