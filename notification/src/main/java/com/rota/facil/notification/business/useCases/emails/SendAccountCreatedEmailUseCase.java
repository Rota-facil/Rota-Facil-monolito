package com.rota.facil.notification.business.useCases.emails;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.messaging.events.internal.UserCreatedEvent;
import com.rota.facil.notification.business.helpers.emails.EmailSender;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;

@UseCase
@RequiredArgsConstructor
public class SendAccountCreatedEmailUseCase {
    private final EmailSender emailSender;

    public void execute(UserCreatedEvent event) {
        var variables = new HashMap<String, Object>();
        variables.put("name", event.name());
        variables.put("prefectureName", event.prefectureName());
        emailSender.execute(event.email(), "Sua conta Rota Fácil foi criada", "account-created", variables);
    }
}
