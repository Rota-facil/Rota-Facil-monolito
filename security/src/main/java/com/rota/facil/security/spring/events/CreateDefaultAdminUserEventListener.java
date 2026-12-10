package com.rota.facil.security.spring.events;

import com.rota.facil.messaging.config.RabbitQueues;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.rota.facil.messaging.events.internal.CreateDefaultAdminUserEvent;
import com.rota.facil.messaging.events.internal.AdminCreatedEvent;
import com.rota.facil.messaging.send.AdminCreatedEventSend;
import com.rota.facil.prefectures.business.helpers.FetchPrefectureByIdHelper;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.security.spring.events.mappers.SecurityUserEventMapper;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateDefaultAdminUserEventListener {
    private final FetchPrefectureByIdHelper fetchPrefectureByIdHelper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityUserEventMapper securityUserEventMapper;
    private final AdminCreatedEventSend adminCreatedEventSend;

    @RabbitListener(queues = RabbitQueues.SECURITY_CREATE_DEFAULT_ADMIN)
    public void execute(CreateDefaultAdminUserEvent event) {
        PrefectureEntity prefectureFound = this.fetchPrefectureByIdHelper.execute(event.prefectureId());
        UserEntity newAdminPrefecture = this.securityUserEventMapper.map(event);

        newAdminPrefecture.setPassword(this.passwordEncoder.encode(newAdminPrefecture.getPassword()));
        newAdminPrefecture.setRole(Role.ADMIN);
        newAdminPrefecture.setPrefecture(prefectureFound);

        userRepository.save(newAdminPrefecture);
        adminCreatedEventSend.execute(new AdminCreatedEvent(event.prefectureId(), event.prefectureName(),
                event.name(), event.email(), event.password()));
    }
}
