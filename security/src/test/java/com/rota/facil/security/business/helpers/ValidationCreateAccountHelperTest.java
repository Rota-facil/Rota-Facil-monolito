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
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.users.domain.Role;

@ExtendWith(MockitoExtension.class)
class ValidationCreateAccountHelperTest {
    @Mock private UserRepository repository;
    @InjectMocks private ValidationCreateAccountHelper helper;
    @Test
    @DisplayName("Deve permitir cadastro sem duplicidade")
    void shouldAllowAccount() {
        UserEntity user = HelperFixture.user(Role.STUDENT);
        when(repository.countUsersByCpf(user.getCpf())).thenReturn(0);
        when(repository.countUsersByEmail(user.getEmail())).thenReturn(0);
        assertDoesNotThrow(() -> helper.execute(user.getCpf(), user.getEmail()));
        verify(repository).countUsersByCpf(user.getCpf());
        verify(repository).countUsersByEmail(user.getEmail());
    }
    @Test
    @DisplayName("Deve rejeitar CPF duplicado")
    void shouldRejectDuplicateCpf() {
        UserEntity user = HelperFixture.user(Role.STUDENT);
        when(repository.countUsersByCpf(user.getCpf())).thenReturn(1);
        assertThrows(CpfAlreadyExistsExceptions.class, () -> helper.execute(user.getCpf(), user.getEmail()));
        verify(repository).countUsersByCpf(user.getCpf());
        verifyNoMoreInteractions(repository);
    }
    @Test
    @DisplayName("Deve rejeitar e-mail duplicado")
    void shouldRejectDuplicateEmail() {
        UserEntity user = HelperFixture.user(Role.STUDENT);
        when(repository.countUsersByCpf(user.getCpf())).thenReturn(0);
        when(repository.countUsersByEmail(user.getEmail())).thenReturn(1);
        assertThrows(EmailAlreadyExistsExceptions.class, () -> helper.execute(user.getCpf(), user.getEmail()));
        verify(repository).countUsersByCpf(user.getCpf());
        verify(repository).countUsersByEmail(user.getEmail());
    }
}
