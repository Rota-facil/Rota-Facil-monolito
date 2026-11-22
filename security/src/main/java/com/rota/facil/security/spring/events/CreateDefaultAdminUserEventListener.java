package com.rota.facil.security.spring.events;

import com.rota.facil.messaging.events.internal.CreateDefaultAdminUserEvent;
import com.rota.facil.prefectures.business.helpers.FetchPrefectureByIdHelper;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.security.spring.events.mappers.SecurityUserEventMapper;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateDefaultAdminUserEventListener {
    private final FetchPrefectureByIdHelper fetchPrefectureByIdHelper;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityUserEventMapper securityUserEventMapper;

    @EventListener
    public void execute(CreateDefaultAdminUserEvent event) {
        PrefectureEntity prefectureFound = this.fetchPrefectureByIdHelper.execute(event.prefectureId());
        UserEntity newAdminPrefecture = this.securityUserEventMapper.map(event);

        newAdminPrefecture.setPassword(this.passwordEncoder.encode(newAdminPrefecture.getPassword()));
        newAdminPrefecture.setRole(Role.ADMIN);
        newAdminPrefecture.setPrefecture(prefectureFound);

        userRepository.save(newAdminPrefecture);
    }
}
