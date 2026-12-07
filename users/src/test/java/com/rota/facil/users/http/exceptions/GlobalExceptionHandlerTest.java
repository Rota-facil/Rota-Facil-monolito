package com.rota.facil.users.http.exceptions;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
class GlobalExceptionHandlerTest {
 private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
 private void check(ResponseEntity<Object> response, int status, Exception error){
  assertEquals(status, response.getStatusCode().value());
  var body = assertInstanceOf(Map.class, response.getBody());
  assertEquals(status, body.get("status"));
  assertEquals("/users", body.get("path"));
  assertEquals(error.getMessage(), body.get("message"));
  assertInstanceOf(LocalDateTime.class, body.get("timestamp"));
 }
 @Test @DisplayName("Retorna status 400 para CpfAlreadyExistsException")
 void cpfAlreadyExistsException(){
  var error = new CpfAlreadyExistsException();
  check(handler.cpfAlreadyExistsException(new MockHttpServletRequest("GET", "/users"), error), 400, error);
 }
 @Test @DisplayName("Retorna status 400 para EmailAlreadyExistsException")
 void emailAlreadyExistsException(){
  var error = new EmailAlreadyExistsException();
  check(handler.emailAlreadyExistsException(new MockHttpServletRequest("GET", "/users"), error), 400, error);
 }
 @Test @DisplayName("Retorna status 404 para UserNotFoundExceptions")
 void userNotFoundExceptions(){
  var error = new UserNotFoundExceptions();
  check(handler.userNotFoundExceptions(new MockHttpServletRequest("GET", "/users"), error), 404, error);
 }
 @Test @DisplayName("Retorna status 400 para NotAllowedToChangePrefectureException")
 void notAllowedToChangePrefectureException(){
  var error = new NotAllowedToChangePrefectureException("Mudanca nao permitida");
  check(handler.notAllowedToChangePrefectureException(new MockHttpServletRequest("GET", "/users"), error), 400, error);
 }
}
