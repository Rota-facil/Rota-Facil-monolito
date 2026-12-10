package com.rota.facil.prefectures.business.useCases.prefectures;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.messaging.audit.AuditActor;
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
    public void execute(UUID prefectureId, AuditActor actor) {
        PrefectureEntity prefecture = fetchPrefectureByIdHelper.execute(prefectureId);

        boolean activeBefore = prefecture.getActive();
        prefecture.deactivate();
        prefectureRepository.save(prefecture);
        prefectureDeactivatedEventSend.execute(new PrefectureDeactivatedEvent(prefectureId));
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "DELETE", "PREFECTURE", prefecture.getId(), actor.id(), actor.name(), actor.email(), actor.role(), prefectureId, true,
                AuditDetails.action(actor.name(), "desativou a prefeitura", prefecture.getName(), prefecture.getId()), java.util.Map.of("active", activeBefore),
                java.util.Map.of("active", false), java.util.List.of("active")
        ));
    }
}
