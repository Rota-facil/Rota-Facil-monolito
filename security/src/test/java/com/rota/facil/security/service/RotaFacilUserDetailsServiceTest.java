package com.rota.facil.security.service;
import com.rota.facil.security.fixture.UserFixture;
import com.rota.facil.security.http.exceptions.UserNotFoundExceptions;
import com.rota.facil.security.user.details.AuthenticatedUser;
import com.rota.facil.users.persistence.repositories.UserRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class RotaFacilUserDetailsServiceTest {
 @Mock UserRepository repository;
 @InjectMocks RotaFacilUserDetailsService service;
 @Test void rejectsActiveAccountWhilePrefectureDeactivationIsStillBeingConsumed() {
     var user=UserFixture.validUser();
     user.setPrefecture(com.rota.facil.prefectures.persistence.entitites.PrefectureEntity.builder()
             .id(java.util.UUID.randomUUID()).active(false).build());
     when(repository.findByEmailAndActiveTrue(user.getEmail())).thenReturn(Optional.of(user));
     assertThrows(UserNotFoundExceptions.class,()->service.loadUserByUsername(user.getEmail()));
 }
 @Test @DisplayName("Carrega usuario ativo pelo email") void success(){
 var user=UserFixture.validUser();
 when(repository.findByEmailAndActiveTrue(user.getEmail())).thenReturn(Optional.of(user));
 var result=(AuthenticatedUser)service.loadUserByUsername(user.getEmail());
 assertEquals(user.getId(),result.getUser().getId());
 assertEquals(user.getEmail(),result.getUser().getEmail());
 assertEquals(user.getName(),result.getUsername());
 assertEquals(user.getPassword(),result.getPassword());
 assertTrue(result.isEnabled());
 verify(repository).findByEmailAndActiveTrue(user.getEmail());
 }
 @Test @DisplayName("Rejeita usuario inexistente ou inativo") void missing(){
 var email=UserFixture.validUser().getEmail();
 when(repository.findByEmailAndActiveTrue(email)).thenReturn(Optional.empty());
 assertThrows(UserNotFoundExceptions.class,()->service.loadUserByUsername(email));
 verify(repository).findByEmailAndActiveTrue(email);
 }

 @Test
 void treatsMissingActiveAccountAsInvalidCredentials() {
     var email = UserFixture.validUser().getEmail();
     when(repository.findByEmailAndActiveTrue(email)).thenReturn(Optional.empty());
     var provider = new DaoAuthenticationProvider(service);
     provider.setPasswordEncoder(new BCryptPasswordEncoder());
     assertThrows(BadCredentialsException.class, () ->
             provider.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(email, "test-password")));
 }
}
