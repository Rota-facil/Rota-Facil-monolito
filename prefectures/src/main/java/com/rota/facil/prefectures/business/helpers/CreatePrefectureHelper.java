package com.rota.facil.prefectures.business.helpers;

import com.rota.facil.messaging.send.CreateDefaultAdminUserEventSend;
import com.rota.facil.prefectures.http.dto.request.prefecture.CreatePrefectureRequest;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.prefectures.persistence.mappers.PrefectureMapper;
import com.rota.facil.prefectures.persistence.repositories.PrefectureRepository;
import com.rota.facil.prefectures.spring.events.mappers.PrefectureUserEventMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class CreatePrefectureHelper {
    private final CreateDefaultAdminUserEventSend createDefaultAdminUserEventSend;
    private final PrefectureMapper prefectureMapper;
    private final PrefectureUserEventMapper prefectureUserEventMapper;
    private final PrefectureRepository prefectureRepository;

    public PrefectureEntity execute(CreatePrefectureRequest request) {
        PrefectureEntity prefecture = prefectureMapper.map(request);

        PrefectureEntity saved = prefectureRepository.save(prefecture);

        createDefaultAdminUserEventSend.execute(this.prefectureUserEventMapper.map(
                request.prefectureUser(),
                prefecture.getId(),
                prefecture.getName()
        ));

        return saved;
    }
}
