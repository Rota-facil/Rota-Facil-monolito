package com.rota.facil.notification.business.useCases.emails;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.messaging.events.internal.DocumentEvaluatedEvent;
import com.rota.facil.notification.business.helpers.emails.EmailSender;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;

@UseCase
@RequiredArgsConstructor
public class SendDocumentEvaluatedEmailUseCase {
    private final EmailSender emailSender;

    public void execute(DocumentEvaluatedEvent event) {
        var variables = new HashMap<String, Object>();
        variables.put("name", event.name());
        variables.put("documentType", event.documentType());
        variables.put("status", event.status());

        String subject = switch (event.status()) {
            case "APPROVED" -> "Seu documento foi aprovado no Rota Fácil";
            case "REJECTED" -> "Seu documento precisa ser reenviado no Rota Fácil";
            default -> "Atualização da análise do seu documento no Rota Fácil";
        };
        emailSender.execute(event.email(), subject, "document-evaluated", variables);
    }
}
