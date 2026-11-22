package com.rota.facil.notification.business.useCases.emails;

import com.rota.facil.annotations.UseCase;
import com.rota.facil.messaging.events.internal.EmailRecipient;
import com.rota.facil.messaging.events.internal.TripCancelledEvent;
import com.rota.facil.notification.business.helpers.emails.EmailSender;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;

@UseCase
@RequiredArgsConstructor
public class SendTripCancelledEmailUseCase {
    private final EmailSender emailSender;

    public void execute(TripCancelledEvent event) {
        for (EmailRecipient student : event.students()) {
            send(student, event.tripName(), event.cancellationReason());
        }
        if (event.driver() != null) send(event.driver(), event.tripName(), event.cancellationReason());
    }

    private void send(EmailRecipient recipient, String tripName, String cancellationReason) {
        var variables = new HashMap<String, Object>();
        variables.put("name", recipient.name());
        variables.put("tripName", tripName);
        variables.put("cancellationReason", cancellationReason);
        emailSender.execute(recipient.email(), "A viagem foi cancelada", "trip-cancelled", variables);
    }
}
