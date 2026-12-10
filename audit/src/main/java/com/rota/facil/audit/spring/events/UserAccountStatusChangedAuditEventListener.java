package com.rota.facil.audit.spring.events;

import com.rota.facil.messaging.config.RabbitQueues;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.rota.facil.audit.business.useCases.RecordAuditEventUseCase;
import com.rota.facil.audit.domain.AuditAction;
import com.rota.facil.audit.domain.AuditResourceType;
import com.rota.facil.audit.domain.RegisterAuditEventData;
import com.rota.facil.messaging.events.internal.UserAccountStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserAccountStatusChangedAuditEventListener {
    private final RecordAuditEventUseCase recordAuditEventUseCase;

    @RabbitListener(queues = RabbitQueues.AUDIT_USER_ACCOUNT_STATUS_CHANGED)
    public void execute(UserAccountStatusChangedEvent event) {
        recordAuditEventUseCase.execute(new RegisterAuditEventData(
                AuditAction.USER_ACCOUNT_STATUS_CHANGED,
                AuditResourceType.USER,
                event.resourceId(),
                event.actorId(),
                event.actorName(),
                event.actorEmail(),
                event.actorRole(),
                event.prefectureId(),
                event.successful(),
                event.description(),
                event.beforeData(),
                event.afterData(),
                event.changedFields()
        ));
    }

}
