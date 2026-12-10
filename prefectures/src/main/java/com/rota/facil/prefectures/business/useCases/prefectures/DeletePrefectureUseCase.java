package com.rota.facil.prefectures.business.useCases.prefectures;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.messaging.send.PrefectureDeactivatedEventSend;
import com.rota.facil.prefectures.business.helpers.FetchPrefectureByIdHelper;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.prefectures.persistence.repositories.PrefectureRepository;
import com.rota.facil.messaging.events.internal.PrefectureDeactivatedEvent;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class DeletePrefectureUseCase {
    private final FetchPrefectureByIdHelper fetchPrefectureByIdHelper;
    private final PrefectureRepository prefectureRepository;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;
    private final PrefectureDeactivatedEventSend prefectureDeactivatedEventSend;

    @Transactional
    public void execute(UUID prefectureId) {
        PrefectureEntity prefecture = fetchPrefectureByIdHelper.execute(prefectureId);

        prefecture.deactivate();
        prefectureRepository.save(prefecture);
        prefectureDeactivatedEventSend.execute(new PrefectureDeactivatedEvent(prefectureId));
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "DELETE", "PREFECTURE", prefecture.getId(), null, null, null, "SUPERUSER", null, true,
                "Prefeitura desativada", java.util.Map.of("active", true),
                java.util.Map.of("active", false), java.util.List.of("active")
        ));
    }
}
