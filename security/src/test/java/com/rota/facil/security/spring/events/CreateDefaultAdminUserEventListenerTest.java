package com.rota.facil.security.spring.events;

import com.rota.facil.messaging.send.AdminCreatedEventSend;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.rota.facil.security.fixture.HelperFixture;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;

import com.rota.facil.messaging.events.internal.CreateDefaultAdminUserEvent;
import com.rota.facil.messaging.events.internal.AdminCreatedEvent;
import com.rota.facil.prefectures.business.helpers.FetchPrefectureByIdHelper;
import com.rota.facil.security.spring.events.mappers.SecurityUserEventMapper;
import com.rota.facil.users.persistence.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.rota.facil.security.fixture.AdminEventFixture;
@ExtendWith(MockitoExtension.class)
class CreateDefaultAdminUserEventListenerTest {
 @Mock FetchPrefectureByIdHelper fetchPrefectureByIdHelper;
 @Mock UserRepository userRepository;
 @Mock PasswordEncoder passwordEncoder;
 @Mock SecurityUserEventMapper securityUserEventMapper;
 @Mock AdminCreatedEventSend adminCreatedEventSend;
 @InjectMocks CreateDefaultAdminUserEventListener listener;
 @Test @DisplayName("Cria administrador com senha codificada") void success(){
  var user=HelperFixture.user(Role.STUDENT); var prefecture=user.getPrefecture(); var event=AdminEventFixture.event(user);
  when(fetchPrefectureByIdHelper.execute(event.prefectureId())).thenReturn(prefecture);
  when(securityUserEventMapper.map(event)).thenReturn(user);
  when(passwordEncoder.encode(event.password())).thenReturn("senha-codificada");
  listener.execute(event);
  assertEquals(Role.ADMIN,user.getRole()); assertEquals(event.prefectureId(),user.getPrefecture().getId()); assertEquals(event.email(),user.getEmail()); assertEquals("senha-codificada",user.getPassword());
  var order=inOrder(userRepository,adminCreatedEventSend);
  order.verify(userRepository).save(user);
  order.verify(adminCreatedEventSend).execute(new AdminCreatedEvent(event.prefectureId(),event.prefectureName(),event.name(),event.email(),event.password()));
 }
 @Test @DisplayName("Nao salva administrador quando consulta falha") void failure(){
  var event=AdminEventFixture.event(HelperFixture.user(Role.STUDENT));
  when(fetchPrefectureByIdHelper.execute(event.prefectureId())).thenThrow(new IllegalStateException("falha de consulta"));
  assertThrows(IllegalStateException.class,()->listener.execute(event)); verifyNoInteractions(userRepository,passwordEncoder,securityUserEventMapper,adminCreatedEventSend);
 }
}
