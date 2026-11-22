package com.rota.facil.notification.business.useCases.emails;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.messaging.events.internal.PrefectureApplicationEvaluatedEvent;
import com.rota.facil.notification.business.helpers.emails.EmailSender;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;

@UseCase
@RequiredArgsConstructor
public class SendPrefectureApplicationEvaluatedEmailUseCase {
    private final EmailSender emailSender;

    public void execute(PrefectureApplicationEvaluatedEvent event) {
        var variables = new HashMap<String, Object>();
        variables.put("name", event.responsibleName());
        variables.put("prefectureName", event.prefectureName());
        variables.put("status", event.status());
        variables.put("rejectionReason", event.rejectionReason());
        variables.put("trackingUrl", event.trackingUrl());

        String template = "APPROVED".equals(event.status())
                ? "prefecture-approved"
                : "REJECTED".equals(event.status())
                ? "prefecture-rejected"
                : "prefecture-analysis";
        String subject = "APPROVED".equals(event.status())
                ? "Sua prefeitura foi aprovada no Rota Fácil"
                : "REJECTED".equals(event.status())
                ? "Atualização da candidatura da sua prefeitura"
                : "Sua candidatura está em análise no Rota Fácil";
        emailSender.execute(event.responsibleEmail(), subject, template, variables);
    }
}
