package com.rota.facil.notification.business.useCases.emails;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.messaging.events.internal.CreateDefaultAdminUserEvent;
import com.rota.facil.notification.business.helpers.emails.EmailSender;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;

@UseCase
@RequiredArgsConstructor
public class SendAdminCreatedEmailUseCase {
    private final EmailSender emailSender;

    public void execute(CreateDefaultAdminUserEvent event) {
        var variables = new HashMap<String, Object>();
        variables.put("name", event.name());
        variables.put("email", event.email());
        variables.put("password", event.password());
        variables.put("prefectureName", event.prefectureName());
        emailSender.execute(event.email(), "Acesso administrativo ao Rota Fácil", "admin-created", variables);
    }
}
