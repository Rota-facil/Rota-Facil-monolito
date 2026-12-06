package com.rota.facil.security.user.details;
import com.rota.facil.security.fixture.UserFixture;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
class AuthenticatedUserTest {
 @Test @DisplayName("Expoe credenciais e autoridade do usuario ativo") void active(){
 var user=UserFixture.validUser(); var details=new AuthenticatedUser(user);
 assertEquals(user.getName(),details.getUsername());
 assertEquals(user.getPassword(),details.getPassword());
 assertEquals("ROLE_"+user.getRole().name(),details.getAuthorities().iterator().next().getAuthority());
 assertEquals(1,details.getAuthorities().size());
 assertTrue(details.isEnabled()); assertTrue(details.isAccountNonExpired());
 assertTrue(details.isAccountNonLocked()); assertTrue(details.isCredentialsNonExpired());
 }
 @Test @DisplayName("Identifica usuario desativado") void inactive(){
 var user=UserFixture.validUser(); user.setActive(false);
 assertFalse(new AuthenticatedUser(user).isEnabled());
 }
}
