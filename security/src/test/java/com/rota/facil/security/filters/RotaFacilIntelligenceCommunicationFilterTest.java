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

import org.springframework.test.util.ReflectionTestUtils;
@ExtendWith(MockitoExtension.class)
class RotaFacilIntelligenceCommunicationFilterTest {
 @Mock RotaFacilUserDetailsService rotaFacilUserDetailsService;
 @Mock FilterChain chain;
 @InjectMocks RotaFacilIntelligenceCommunicationFilter filter;
 @AfterEach void clear(){SecurityContextHolder.clearContext();}
 @Test @DisplayName("Autentica requisicao interna valida") void success() throws Exception {
  ReflectionTestUtils.setField(filter,"API_KEY_INTELLIGENCE","chave-ficticia");
  var user=HelperFixture.user(Role.ADMIN); var request=FilterFixture.request("x-api-key","chave-ficticia"); request.addHeader("x-user-email",user.getEmail()); var response=new MockHttpServletResponse();
  when(rotaFacilUserDetailsService.loadUserByUsername(user.getEmail())).thenReturn(new AuthenticatedUser(user));
  filter.doFilterInternal(request,response,chain);
  assertSame(user,SecurityContextHolder.getContext().getAuthentication().getPrincipal()); verify(chain).doFilter(request,response);
 }
 @Test @DisplayName("Rejeita chave invalida") void invalid() throws Exception {
  ReflectionTestUtils.setField(filter,"API_KEY_INTELLIGENCE","chave-ficticia");
  var request=FilterFixture.request("x-api-key","incorreta"); var response=new MockHttpServletResponse();
  filter.doFilterInternal(request,response,chain); assertEquals(401,response.getStatus()); verifyNoInteractions(chain,rotaFacilUserDetailsService);
 }
 @Test @DisplayName("Rejeita email ausente") void missingEmail() throws Exception {
  ReflectionTestUtils.setField(filter,"API_KEY_INTELLIGENCE","chave-ficticia");
  var request=FilterFixture.request("x-api-key","chave-ficticia"); var response=new MockHttpServletResponse();
  filter.doFilterInternal(request,response,chain); assertEquals(401,response.getStatus()); verifyNoInteractions(chain,rotaFacilUserDetailsService);
 }
}
