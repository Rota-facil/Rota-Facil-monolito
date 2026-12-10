package com.rota.facil.users.spring.events;

import com.rota.facil.messaging.config.RabbitQueues;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.rota.facil.messaging.events.internal.PrefectureDeactivatedEvent;
import com.rota.facil.users.persistence.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PrefectureDeactivatedUserEventListener {
    private final UserRepository userRepository;

    @RabbitListener(queues = RabbitQueues.USERS_PREFECTURE_DEACTIVATED)
    public void execute(PrefectureDeactivatedEvent event) {
        userRepository.prepareDriversForDeactivation(event.prefectureId());
        userRepository.deactivateDriversAndAdminsByPrefectureId(event.prefectureId());
        userRepository.disassociateNonOperationalUsersByPrefectureId(event.prefectureId());
    }
}
