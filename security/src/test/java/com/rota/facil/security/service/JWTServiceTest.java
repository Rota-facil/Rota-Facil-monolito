package com.rota.facil.security.service;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.rota.facil.security.fixture.HelperFixture;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;

import com.rota.facil.security.business.helpers.FindUserTokenByAccessTokenHelper;
import com.rota.facil.security.persistence.repositories.UserTokenRepository;
import com.rota.facil.security.fixture.LoginFixture;
import java.security.KeyPairGenerator;
@ExtendWith(MockitoExtension.class)
class JWTServiceTest {
 @Mock UserTokenRepository userTokenRepository;
 @Mock FindUserTokenByAccessTokenHelper findUserTokenByAccessTokenHelper;
 private JWTService service() throws Exception {
  var generator=KeyPairGenerator.getInstance("RSA"); generator.initialize(2048); var keys=generator.generateKeyPair();
  return new JWTService(keys.getPublic(),keys.getPrivate(),userTokenRepository,findUserTokenByAccessTokenHelper);
 }
 @Test @DisplayName("Gera token assinado e valida usuario") void success() throws Exception {
  var service=service(); var user=HelperFixture.user(Role.STUDENT); var token=service.generateRefreshToken(user);
  when(findUserTokenByAccessTokenHelper.execute(token)).thenReturn(LoginFixture.userToken(user));
  assertEquals(user.getEmail(),service.extractEmail(token)); assertTrue(service.extractDate(token).after(new java.util.Date())); assertTrue(service.validateToken(token)); verify(findUserTokenByAccessTokenHelper).execute(token);
 }
 @Test @DisplayName("Rejeita token malformado") void invalid() throws Exception {
  var service=service(); assertThrows(io.jsonwebtoken.JwtException.class,()->service.extractEmail("token-invalido"));
 }
}
