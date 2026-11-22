package com.rota.facil.notification.business.useCases.emails;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.messaging.events.internal.EmailRecipient;
import com.rota.facil.messaging.events.internal.TripStartedEvent;
import com.rota.facil.notification.business.helpers.emails.EmailSender;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;

@UseCase
@RequiredArgsConstructor
public class SendTripStartedEmailUseCase {
    private final EmailSender emailSender;

    public void execute(TripStartedEvent event) {
        for (EmailRecipient student : event.students()) {
            send(student, "A viagem foi iniciada", "trip-started", event.tripName());
        }
    }

    private void send(EmailRecipient recipient, String subject, String template, String tripName) {
        var variables = new HashMap<String, Object>();
        variables.put("name", recipient.name());
        variables.put("tripName", tripName);
        emailSender.execute(recipient.email(), subject, template, variables);
    }
}
