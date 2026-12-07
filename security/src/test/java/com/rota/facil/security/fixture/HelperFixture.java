package com.rota.facil.security.fixture;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureEntity;
import com.rota.facil.files.persistence.entities.FileWithValidationEntity;
import com.rota.facil.files.domain.enums.FileValidationStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import java.util.List;
import java.util.UUID;
public final class HelperFixture {
    private HelperFixture() {}
    public static UserEntity user(Role role) {
        UserEntity user = UserFixture.validUser();
        user.setRole(role);
        user.setCpf("12345678900");
        user.setPrefecture(PrefectureEntity.builder().id(UUID.randomUUID()).name("Prefeitura Teste").build());
        return user;
    }
    public static FileWithValidationEntity document(FileValidationStatus status) {
        return FileWithValidationEntity.builder().id(UUID.randomUUID()).validationStatus(status).build();
    }
    public static Authentication authentication(UserEntity user, boolean authenticated) {
        return authenticated ? new UsernamePasswordAuthenticationToken(user, null, List.of())
                : new UsernamePasswordAuthenticationToken(user, null);
    }
}
