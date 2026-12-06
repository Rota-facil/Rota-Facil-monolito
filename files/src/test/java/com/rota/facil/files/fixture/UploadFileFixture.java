package com.rota.facil.files.fixture;

import java.util.UUID;
import org.springframework.mock.web.MockMultipartFile;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
public final class UploadFileFixture {
    private UploadFileFixture() {}
    public static UserEntity user() {
        return UserEntity.builder().id(UUID.randomUUID()).email("teste@example.com")
            .prefecture(PrefectureEntity.builder().id(UUID.randomUUID()).name("Municipio").build()).build();
    }
    public static MockMultipartFile photo() {
        return new MockMultipartFile("file", "foto.png", "image/png", new byte[]{1,2,3});
    }
}
