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

import com.rota.facil.security.business.helpers.UserEligibilityValidatorHelper;
import org.springframework.web.servlet.HandlerExceptionResolver;
@ExtendWith(MockitoExtension.class)
class RotaFacilUserEligibilityFilterTest {
 @Mock UserEligibilityValidatorHelper userEligibilityValidatorHelper;
 @Mock HandlerExceptionResolver handlerExceptionResolver;
 @InjectMocks RotaFacilUserEligibilityFilter filter;
 @Test @DisplayName("Aplica filtro nas operacoes de viagem") void applies() throws Exception {
  for(String operation: java.util.List.of("join","init","return","cancel")) assertFalse(filter.shouldNotFilter(FilterFixture.path("POST","/trips/teste/"+operation)));
 }
 @Test @DisplayName("Ignora operacoes fora do escopo") void skips() throws Exception {
  assertTrue(filter.shouldNotFilter(FilterFixture.path("GET","/users")));
 }
}
