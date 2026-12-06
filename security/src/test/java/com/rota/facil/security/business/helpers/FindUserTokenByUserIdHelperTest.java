package com.rota.facil.security.business.helpers;

import com.rota.facil.security.fixture.*;
import com.rota.facil.security.http.exceptions.*;
import com.rota.facil.security.persistence.entities.UserTokenEntity;
import com.rota.facil.security.persistence.repositories.UserTokenRepository;
import com.rota.facil.users.persistence.entities.UserEntity;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FindUserTokenByUserIdHelperTest {
    @Mock private UserTokenRepository repository;
    @InjectMocks private FindUserTokenByUserIdHelper helper;

    @Test
    @DisplayName("Deve encontrar o token solicitado")
    void shouldFindToken() {
        UserEntity user = UserFixture.validUser();
        UserTokenEntity token = LoginFixture.userToken(user);
        UUID request = user.getId();
        when(repository.findByUserId(request)).thenReturn(Optional.of(token));
        UserTokenEntity response = helper.execute(request);
        assertNotNull(response);
        assertEquals(token.getAccessToken(), response.getAccessToken());
        assertEquals(token.getRefreshToken(), response.getRefreshToken());
        assertEquals(user.getId(), response.getUser().getId());
        verify(repository).findByUserId(request);
    }

    @Test
    @DisplayName("Deve rejeitar token inexistente")
    void shouldRejectMissingToken() {
        UserEntity user = UserFixture.validUser();
        UserTokenEntity token = LoginFixture.userToken(user);
        UUID request = user.getId();
        when(repository.findByUserId(request)).thenReturn(Optional.empty());
        assertThrows(UserTokenNotFoundExceptions.class, () -> helper.execute(request));
        verify(repository).findByUserId(request);
    }
}
