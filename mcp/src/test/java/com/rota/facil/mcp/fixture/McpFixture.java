package com.rota.facil.mcp.fixture;
import java.util.UUID;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.files.persistence.entities.FileEntity;
import com.rota.facil.security.persistence.entities.UserTokenEntity;
public final class McpFixture {
    private McpFixture() {}
    public static UserEntity user() { return UserEntity.builder().id(UUID.randomUUID()).name("Gestor").build(); }
    public static FileEntity file() { return FileEntity.builder().id(UUID.randomUUID()).originalFilename("relatorio.pdf").build(); }
    public static UserTokenEntity token() { return UserTokenEntity.builder().accessToken("test-token").build(); }
}
