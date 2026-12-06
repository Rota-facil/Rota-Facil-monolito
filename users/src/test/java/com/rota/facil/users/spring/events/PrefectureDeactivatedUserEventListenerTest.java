package com.rota.facil.users.spring.events;
import com.rota.facil.messaging.events.internal.PrefectureDeactivatedEvent;
import com.rota.facil.users.persistence.repositories.UserRepository;
import com.rota.facil.users.fixture.UsersFixture;
import com.rota.facil.users.domain.Role;
import org.springframework.dao.DataAccessResourceFailureException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class PrefectureDeactivatedUserEventListenerTest {
 @Mock UserRepository repository;
 @InjectMocks PrefectureDeactivatedUserEventListener listener;
 @Test @DisplayName("Desativa e desvincula usuarios na ordem correta")
 void success(){
  var id = UsersFixture.user(Role.ADMIN).getPrefecture().getId();
  listener.execute(new PrefectureDeactivatedEvent(id));
  var order = inOrder(repository);
  order.verify(repository).prepareDriversForDeactivation(id);
  order.verify(repository).deactivateDriversAndAdminsByPrefectureId(id);
  order.verify(repository).disassociateNonOperationalUsersByPrefectureId(id);
  order.verifyNoMoreInteractions();
 }
 @Test @DisplayName("Interrompe operacoes quando a persistencia falha")
 void error(){
  var id = UsersFixture.user(Role.ADMIN).getPrefecture().getId();
  var error = new DataAccessResourceFailureException("Falha simulada");
  doThrow(error).when(repository).prepareDriversForDeactivation(id);
  assertSame(error, assertThrows(DataAccessResourceFailureException.class, () -> listener.execute(new PrefectureDeactivatedEvent(id))));
  verify(repository).prepareDriversForDeactivation(id);
  verifyNoMoreInteractions(repository);
 }
}
