package com.rota.facil.interactions.business.useCases.feedbacks;

import com.rota.facil.messaging.audit.AuditDetails;

import com.rota.facil.messaging.send.AuditEventRequestedEventSend;
import com.rota.facil.interactions.http.exceptions.EvaluateYourSelfException;
import com.rota.facil.interactions.http.exceptions.EvaluationSameRoleException;
import com.rota.facil.interactions.http.dto.request.feedbacks.SendFeedBackRequest;
import com.rota.facil.interactions.http.dto.response.feedbacks.FeedBackResponse;
import com.rota.facil.interactions.persistence.entities.FeedBackEntity;
import com.rota.facil.interactions.persistence.entities.FeedBackRepository;
import com.rota.facil.interactions.persistence.mappers.FeedBackMapper;
import com.rota.facil.users.http.exceptions.UserNotFoundExceptions;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.messaging.events.internal.AuditEventRequestedEvent;
import lombok.RequiredArgsConstructor;
import com.rota.facil.annotations.UseCase;

@UseCase
@RequiredArgsConstructor
public class SendFeedbackToUserUseCase {
    private final UserRepository userRepository;
    private final FeedBackRepository feedBackRepository;
    private final FeedBackMapper feedBackMapper;
    private final AuditEventRequestedEventSend auditEventRequestedEventSend;

    public FeedBackResponse execute(UserEntity currentUser, SendFeedBackRequest request) {
        if (currentUser.getId().equals(request.receiverId())) throw new EvaluateYourSelfException();

        UserEntity receiver = this.userRepository.findByIdAndPrefectureIdActive(request.receiverId(), currentUser.getPrefecture().getId())
                .orElseThrow(UserNotFoundExceptions::new);

        if (currentUser.getRole().equals(receiver.getRole())) throw new EvaluationSameRoleException("Apenas motoristas e alunos podem se avaliar entre si");

        FeedBackEntity newFeedback = FeedBackEntity.builder()
                .sender(currentUser)
                .receiver(receiver)
                .feedback(request.feedback())
                .note(request.note())
                .build();

        FeedBackEntity savedFeedback = this.feedBackRepository.save(newFeedback);

        receiver.setScore(this.feedBackRepository.calculateMediaOfReceiverByUserId(receiver.getId()));
        this.userRepository.save(receiver);
        auditEventRequestedEventSend.execute(new AuditEventRequestedEvent(
                "FEEDBACK_SENT", "FEEDBACK", savedFeedback.getId(), currentUser.getId(), currentUser.getName(),
                currentUser.getEmail(), currentUser.getRole().name(), currentUser.getPrefecture().getId(), true,
                AuditDetails.action(currentUser.getName(), "enviou uma avaliação para", receiver.getName(), receiver.getId())
                        + " Nota: " + request.note() + ".", java.util.Map.of(),
                java.util.Map.of("receiverId", receiver.getId(), "note", request.note()),
                java.util.List.of("feedback", "note")
        ));

        return this.feedBackMapper.map(savedFeedback);
    }
}
