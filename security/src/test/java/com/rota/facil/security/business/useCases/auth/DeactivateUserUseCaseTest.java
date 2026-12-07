package com.rota.facil.security.business.useCases.auth;
import com.rota.facil.security.fixture.*;
import com.rota.facil.security.business.helpers.*;
import com.rota.facil.security.persistence.entities.*;
import com.rota.facil.security.persistence.repositories.*;
import com.rota.facil.security.http.exceptions.*;
import com.rota.facil.security.service.JWTService;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.users.domain.Role;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import com.rota.facil.audit.business.useCases.RecordAuditEventUseCase;
import com.rota.facil.audit.domain.*;
import org.springframework.dao.DataAccessResourceFailureException;
import java.util.Map;
import java.util.List;
@ExtendWith(MockitoExtension.class)
class DeactivateUserUseCaseTest {
    @Mock private UserRepository userRepository;
    @Mock private UserTokenRepository userTokenRepository;
    @Mock private RecordAuditEventUseCase recordAuditEventUseCase;
    @InjectMocks private DeactivateUserUseCase useCase;
    @Test @DisplayName("Deve desativar conta e registrar auditoria")
    void shouldDeactivate() {
        var user = UserFixture.validUser();
        user.setPrefecture(AccountFixture.prefecture());
        useCase.execute(user);
        assertFalse(user.getActive());
        verify(userRepository).save(user);
        verify(userTokenRepository).deleteByUserId(user.getId());
        var captor = ArgumentCaptor.forClass(RegisterAuditEventData.class);
        verify(recordAuditEventUseCase).execute(captor.capture());
        var audit = captor.getValue();
        assertEquals(AuditAction.USER_ACCOUNT_STATUS_CHANGED, audit.action());
        assertEquals(AuditResourceType.USER, audit.resourceType());
        assertEquals(user.getId(), audit.resourceId());
        assertEquals(user.getId(), audit.actorId());
        assertEquals(user.getName(), audit.actorName());
        assertEquals(user.getEmail(), audit.actorEmail());
        assertEquals(user.getRole().name(), audit.actorRole());
        assertEquals(user.getPrefecture().getId(), audit.prefectureId());
        assertTrue(audit.successful());
        assertEquals(Map.of("active", true), audit.beforeData());
        assertEquals(Map.of("active", false), audit.afterData());
        assertEquals(List.of("active"), audit.changedFields());
    }
    @Test @DisplayName("Deve interromper desativação quando persistência falhar")
    void shouldPropagatePersistenceFailure() {
        var user = UserFixture.validUser();
        when(userRepository.save(user)).thenThrow(new DataAccessResourceFailureException("Falha de persistência"));
        assertThrows(DataAccessResourceFailureException.class, () -> useCase.execute(user));
        verify(userRepository).save(user);
        verifyNoInteractions(userTokenRepository, recordAuditEventUseCase);
    }
}
