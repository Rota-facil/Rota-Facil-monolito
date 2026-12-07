package com.rota.facil.security.fixture;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.security.http.dto.request.user.CreateAccountRequest;
import java.util.UUID;
public final class AccountFixture {
    private AccountFixture() {}
    public static PrefectureEntity prefecture() {
        return PrefectureEntity.builder().id(UUID.randomUUID()).name("Prefeitura Teste").build();
    }
    public static CreateAccountRequest request(PrefectureEntity prefecture) {
        return new CreateAccountRequest(prefecture.getId(), "Usuario Teste", "usuario@example.com", "12345678909", "senha-ficticia");
    }
}
