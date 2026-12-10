package com.rota.facil.security.filters;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.rota.facil.security.fixture.HelperFixture;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.persistence.entities.UserEntity;

import jakarta.servlet.FilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import com.rota.facil.security.service.*;
import com.rota.facil.security.user.details.AuthenticatedUser;
import com.rota.facil.security.fixture.FilterFixture;

@ExtendWith(MockitoExtension.class)
class RotaFacilAuthenticationFilterTest {
 @Mock JWTService jwtService;
 @Mock RotaFacilUserDetailsService rotaFacilUserDetailsService;
 @Mock tools.jackson.databind.ObjectMapper objectMapper;
 @Mock FilterChain chain;
 @InjectMocks RotaFacilAuthenticationFilter filter;
 @AfterEach void clear(){SecurityContextHolder.clearContext();}
 @Test @DisplayName("Autentica usuario com token valido") void success() throws Exception {
  var user=HelperFixture.user(Role.STUDENT); var request=FilterFixture.request("Authorization","Bearer token-teste"); var response=new MockHttpServletResponse();
  when(jwtService.extractEmail("token-teste")).thenReturn(user.getEmail());
  when(rotaFacilUserDetailsService.loadUserByUsername(user.getEmail())).thenReturn(new AuthenticatedUser(user));
  when(jwtService.validateToken("token-teste")).thenReturn(true);
  filter.doFilterInternal(request,response,chain);
  assertSame(user,SecurityContextHolder.getContext().getAuthentication().getPrincipal());
  assertTrue(SecurityContextHolder.getContext().getAuthentication().isAuthenticated());
  verify(chain).doFilter(request,response);
 }
 @Test @DisplayName("Nao autentica token invalido") void invalid() throws Exception {
  var user=HelperFixture.user(Role.STUDENT); var request=FilterFixture.request("Authorization","Bearer token-teste"); var response=new MockHttpServletResponse();
  when(jwtService.extractEmail("token-teste")).thenReturn(user.getEmail());
  when(rotaFacilUserDetailsService.loadUserByUsername(user.getEmail())).thenReturn(new AuthenticatedUser(user));
  when(jwtService.validateToken("token-teste")).thenReturn(false);
  filter.doFilterInternal(request,response,chain);
  assertNull(SecurityContextHolder.getContext().getAuthentication()); verify(chain).doFilter(request,response);
 }
 @Test @DisplayName("Retorna 401 quando usuario ou prefeitura esta inativo")
 void inactiveTenantIsUnauthorized() throws Exception {
  var request=FilterFixture.request("Authorization","Bearer token-teste");
  var response=new MockHttpServletResponse();
  when(jwtService.extractEmail("token-teste")).thenReturn("inactive@example.test");
  when(rotaFacilUserDetailsService.loadUserByUsername("inactive@example.test"))
    .thenThrow(new com.rota.facil.security.http.exceptions.UserNotFoundExceptions());
  filter.doFilterInternal(request,response,chain);
  assertEquals(401,response.getStatus());
  assertNull(SecurityContextHolder.getContext().getAuthentication());
  verifyNoInteractions(chain);
 }
}
