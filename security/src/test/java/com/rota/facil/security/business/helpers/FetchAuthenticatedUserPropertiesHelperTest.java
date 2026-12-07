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
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class FetchAuthenticatedUserPropertiesHelperTest {
    @InjectMocks private FetchAuthenticatedUserPropertiesHelper helper;
    @AfterEach
    void clearContext() { SecurityContextHolder.clearContext(); }
    @Test
    @DisplayName("Deve retornar o usuário autenticado")
    void shouldReturnAuthenticatedUser() {
        UserEntity user = UserFixture.validUser();
        SecurityContextHolder.getContext().setAuthentication(HelperFixture.authentication(user, true));
        UserEntity response = helper.execute();
        assertNotNull(response);
        assertEquals(user.getId(), response.getId());
        assertEquals(user.getName(), response.getName());
        assertEquals(user.getEmail(), response.getEmail());
        assertEquals(user.getRole(), response.getRole());
    }
    @Test
    @DisplayName("Deve rejeitar ausência de autenticação")
    void shouldRejectMissingAuthentication() {
        SecurityContextHolder.clearContext();
        assertEquals("Usuário não autenticado", assertThrows(RuntimeException.class, helper::execute).getMessage());
    }
    @Test
    @DisplayName("Deve rejeitar autenticação não confirmada")
    void shouldRejectUnauthenticatedUser() {
        SecurityContextHolder.getContext().setAuthentication(HelperFixture.authentication(UserFixture.validUser(), false));
        assertEquals("Usuário não autenticado", assertThrows(RuntimeException.class, helper::execute).getMessage());
    }
}
