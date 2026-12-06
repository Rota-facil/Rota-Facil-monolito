package com.rota.facil.security.http.controllers;
import com.rota.facil.security.business.useCases.auth.*;
import com.rota.facil.security.fixture.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class AuthControllerTest {
 @Mock CreateAccountUseCase createAccountUseCase;
 @Mock CompleteGoogleLoginUseCase completeGoogleLoginUseCase;
 @Mock LoginUseCase loginUseCase;
 @Mock LogoutUseCase logoutUseCase;
 @Mock DeactivateUserUseCase deactivateUserUseCase;
 @InjectMocks AuthController controller;
 @Test @DisplayName("createAccount: sucesso") void createAccountSuccess(){
 var request=AccountFixture.request(AccountFixture.prefecture());
 var expected=ControllerFixture.token(); when(createAccountUseCase.execute(request)).thenReturn(expected);
 var result=controller.createAccount(request); assertEquals(HttpStatus.CREATED,result.getStatusCode());
 assertNotNull(result.getBody()); assertEquals(expected.accessToken(),result.getBody().accessToken()); assertEquals(expected.refreshToken(),result.getBody().refreshToken());
 verify(createAccountUseCase).execute(request);
 }
 @Test @DisplayName("createAccount: propaga falha do caso de uso") void createAccountError(){
 var request=AccountFixture.request(AccountFixture.prefecture());
 var failure=new DataAccessResourceFailureException("Falha simulada");
 when(createAccountUseCase.execute(request)).thenThrow(failure);
 assertSame(failure,assertThrows(DataAccessResourceFailureException.class,()->controller.createAccount(request))); verify(createAccountUseCase).execute(request);
 }
 @Test @DisplayName("login: sucesso") void loginSuccess(){
 var request=LoginFixture.validRequest();
 var expected=ControllerFixture.token(); when(loginUseCase.execute(request)).thenReturn(expected);
 var result=controller.login(request); assertEquals(HttpStatus.OK,result.getStatusCode());
 assertNotNull(result.getBody()); assertEquals(expected.accessToken(),result.getBody().accessToken()); assertEquals(expected.refreshToken(),result.getBody().refreshToken());
 verify(loginUseCase).execute(request);
 }
 @Test @DisplayName("login: propaga falha do caso de uso") void loginError(){
 var request=LoginFixture.validRequest();
 var failure=new DataAccessResourceFailureException("Falha simulada");
 when(loginUseCase.execute(request)).thenThrow(failure);
 assertSame(failure,assertThrows(DataAccessResourceFailureException.class,()->controller.login(request))); verify(loginUseCase).execute(request);
 }
 @Test @DisplayName("completeGoogleLogin: sucesso") void completeGoogleLoginSuccess(){
 var request=GoogleLoginFixture.request(AccountFixture.prefecture()); var id=UUID.randomUUID();
 var expected=ControllerFixture.token(); when(completeGoogleLoginUseCase.execute(id, request)).thenReturn(expected);
 var result=controller.completeGoogleLogin(id, request); assertEquals(HttpStatus.OK,result.getStatusCode());
 assertNotNull(result.getBody()); assertEquals(expected.accessToken(),result.getBody().accessToken()); assertEquals(expected.refreshToken(),result.getBody().refreshToken());
 verify(completeGoogleLoginUseCase).execute(id, request);
 }
 @Test @DisplayName("completeGoogleLogin: propaga falha do caso de uso") void completeGoogleLoginError(){
 var request=GoogleLoginFixture.request(AccountFixture.prefecture()); var id=UUID.randomUUID();
 var failure=new DataAccessResourceFailureException("Falha simulada");
 when(completeGoogleLoginUseCase.execute(id, request)).thenThrow(failure);
 assertSame(failure,assertThrows(DataAccessResourceFailureException.class,()->controller.completeGoogleLogin(id, request))); verify(completeGoogleLoginUseCase).execute(id, request);
 }
 @Test @DisplayName("logout: sucesso") void logoutSuccess(){
 var user=UserFixture.validUser();
 var result=controller.logout(user); assertEquals(HttpStatus.OK,result.getStatusCode());
 assertNull(result.getBody());
 verify(logoutUseCase).execute(user);
 }
 @Test @DisplayName("logout: propaga falha do caso de uso") void logoutError(){
 var user=UserFixture.validUser();
 var failure=new DataAccessResourceFailureException("Falha simulada");
 doThrow(failure).when(logoutUseCase).execute(user);
 assertSame(failure,assertThrows(DataAccessResourceFailureException.class,()->controller.logout(user))); verify(logoutUseCase).execute(user);
 }
 @Test @DisplayName("deactivateUser: sucesso") void deactivateUserSuccess(){
 var user=UserFixture.validUser();
 var result=controller.deactivateUser(user); assertEquals(HttpStatus.OK,result.getStatusCode());
 assertNull(result.getBody());
 verify(deactivateUserUseCase).execute(user);
 }
 @Test @DisplayName("deactivateUser: propaga falha do caso de uso") void deactivateUserError(){
 var user=UserFixture.validUser();
 var failure=new DataAccessResourceFailureException("Falha simulada");
 doThrow(failure).when(deactivateUserUseCase).execute(user);
 assertSame(failure,assertThrows(DataAccessResourceFailureException.class,()->controller.deactivateUser(user))); verify(deactivateUserUseCase).execute(user);
 }
}
