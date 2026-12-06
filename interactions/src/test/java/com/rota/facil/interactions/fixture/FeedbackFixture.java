package com.rota.facil.interactions.fixture;

import com.rota.facil.interactions.persistence.entities.FeedBackEntity;
import com.rota.facil.interactions.http.dto.request.feedbacks.SendFeedBackRequest;
import com.rota.facil.interactions.http.dto.response.feedbacks.FeedBackResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.domain.Role;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import java.util.UUID;

public final class FeedbackFixture {
    private FeedbackFixture() {}
    public static UserEntity sender() {
        return UserEntity.builder().id(UUID.randomUUID()).name("Aluno").email("aluno@example.com")
                .role(Role.STUDENT).prefecture(PrefectureEntity.builder().id(UUID.randomUUID()).build()).build();
    }
    public static UserEntity receiver(UserEntity sender) {
        return UserEntity.builder().id(UUID.randomUUID()).name("Motorista").email("motorista@example.com")
                .role(Role.DRIVER).prefecture(sender.getPrefecture()).build();
    }
    public static SendFeedBackRequest request(UserEntity receiver) {
        return new SendFeedBackRequest("Bom atendimento", 4.0, receiver.getId());
    }
    public static FeedBackEntity entity(UserEntity sender, UserEntity receiver) {
        return FeedBackEntity.builder().id(UUID.randomUUID()).sender(sender).receiver(receiver)
                .feedback("Bom atendimento").note(4.0).build();
    }
    public static FeedBackResponse response(FeedBackEntity entity) {
        return new FeedBackResponse(entity.getSender().getEmail(), entity.getReceiver().getEmail(),
                entity.getNote(), entity.getFeedback(), entity.getCreatedAt());
    }
}
