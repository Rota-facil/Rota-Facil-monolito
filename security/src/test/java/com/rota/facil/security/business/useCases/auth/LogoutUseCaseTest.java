package com.rota.facil.security.business.useCases.auth;

import com.rota.facil.security.fixture.UserFixture;
import com.rota.facil.security.persistence.repositories.UserTokenRepository;
import com.rota.facil.users.persistence.entities.UserEntity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.dao.DataAccessResourceFailureException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class LogoutUseCaseTest {

    @Mock
    private UserTokenRepository userTokenRepository;

    @InjectMocks
    private LogoutUseCase logoutUseCase;

    @Test
    @DisplayName("Deve realizar logout com sucesso")
    void shouldLogoutSuccessfully() {

        // Arrange
        UserEntity user = UserFixture.validUser();

        // Act
        assertDoesNotThrow(
                () -> logoutUseCase.execute(user)
        );

        // Assert
        verify(userTokenRepository)
                .deleteByUserId(user.getId());

        verifyNoMoreInteractions(userTokenRepository);
    }

    @Test
    @DisplayName("Deve propagar exceção quando ocorrer falha ao realizar logout")
    void shouldThrowExceptionWhenLogoutFails() {

        // Arrange
        UserEntity user = UserFixture.validUser();

        doThrow(new DataAccessResourceFailureException(
                "Falha ao excluir tokens do usuário"
        )).when(userTokenRepository)
                .deleteByUserId(user.getId());

        // Act
        DataAccessResourceFailureException exception = assertThrows(
                DataAccessResourceFailureException.class,
                () -> logoutUseCase.execute(user)
        );

        // Assert
        assertEquals(
                "Falha ao excluir tokens do usuário",
                exception.getMessage()
        );

        verify(userTokenRepository)
                .deleteByUserId(user.getId());

        verifyNoMoreInteractions(userTokenRepository);
    }
}