package com.rota.facil.users.http.controllers;
import com.rota.facil.users.business.useCases.admin.*;
import com.rota.facil.users.business.useCases.users.*;
import com.rota.facil.users.fixture.*;
import com.rota.facil.users.domain.Role;
import com.rota.facil.users.http.exceptions.UserNotFoundExceptions;
import org.springframework.data.domain.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class UsersControllersTest {
 @InjectMocks UsersControllers controller;
 @Mock CreateDriverUseCase createDriver;
 @Mock ListDriversUseCase listDrivers;
 @Mock ListStudentsUseCase listStudents;
 @Mock FetchMeUseCase fetchMe;
 @Mock UpdateAccountUseCase updateAccount;
 @Mock ChangePrefectureUseCase changePrefecture;
 @Test @DisplayName("createDriver: retorna resposta do caso de uso")
 void createDriverSuccess() {
  var user = UsersFixture.user(Role.ADMIN);
  var request = UserWriteFixture.createRequest();
  var expected = UsersFixture.response(UserWriteFixture.driver(request));
  when(createDriver.execute(user, request)).thenReturn(expected);
  var response = controller.createDriver(user, request);
  assertEquals(200, response.getStatusCode().value());
  assertEquals(expected, response.getBody());
  verify(createDriver).execute(user, request);
 }
 @Test @DisplayName("createDriver: propaga erro do caso de uso")
 void createDriverError() {
  var user = UsersFixture.user(Role.ADMIN);
  var request = UserWriteFixture.createRequest();
  var error = new UserNotFoundExceptions();
  when(createDriver.execute(user, request)).thenThrow(error);
  assertSame(error, assertThrows(UserNotFoundExceptions.class, () -> controller.createDriver(user, request)));
  verify(createDriver).execute(user, request);
 }
 @Test @DisplayName("listDrivers: retorna resposta do caso de uso")
 void listDriversSuccess() {
  var user = UsersFixture.user(Role.ADMIN);
  
  var expected = List.of(UsersFixture.response(user));
  when(listDrivers.execute(user)).thenReturn(expected);
  var response = controller.listDrivers(user);
  assertEquals(200, response.getStatusCode().value());
  assertEquals(expected, response.getBody());
  verify(listDrivers).execute(user);
 }
 @Test @DisplayName("listDrivers: propaga erro do caso de uso")
 void listDriversError() {
  var user = UsersFixture.user(Role.ADMIN);
  
  var error = new UserNotFoundExceptions();
  when(listDrivers.execute(user)).thenThrow(error);
  assertSame(error, assertThrows(UserNotFoundExceptions.class, () -> controller.listDrivers(user)));
  verify(listDrivers).execute(user);
 }
 @Test @DisplayName("listStudents: retorna resposta do caso de uso")
 void listStudentsSuccess() {
  var user = UsersFixture.user(Role.ADMIN);
  var pageable = PageRequest.of(0, 10);
  var expected = new PageImpl<>(List.of(UsersFixture.response(user)));
  when(listStudents.execute(user, pageable)).thenReturn(expected);
  var response = controller.listStudents(user, pageable);
  assertEquals(200, response.getStatusCode().value());
  assertEquals(expected, response.getBody());
  verify(listStudents).execute(user, pageable);
 }
 @Test @DisplayName("listStudents: propaga erro do caso de uso")
 void listStudentsError() {
  var user = UsersFixture.user(Role.ADMIN);
  var pageable = PageRequest.of(0, 10);
  var error = new UserNotFoundExceptions();
  when(listStudents.execute(user, pageable)).thenThrow(error);
  assertSame(error, assertThrows(UserNotFoundExceptions.class, () -> controller.listStudents(user, pageable)));
  verify(listStudents).execute(user, pageable);
 }
 @Test @DisplayName("fetchMe: retorna resposta do caso de uso")
 void fetchMeSuccess() {
  var user = UsersFixture.user(Role.ADMIN);
  
  var expected = UsersFixture.response(user);
  when(fetchMe.execute(user)).thenReturn(expected);
  var response = controller.fetchMe(user);
  assertEquals(200, response.getStatusCode().value());
  assertEquals(expected, response.getBody());
  verify(fetchMe).execute(user);
 }
 @Test @DisplayName("fetchMe: propaga erro do caso de uso")
 void fetchMeError() {
  var user = UsersFixture.user(Role.ADMIN);
  
  var error = new UserNotFoundExceptions();
  when(fetchMe.execute(user)).thenThrow(error);
  assertSame(error, assertThrows(UserNotFoundExceptions.class, () -> controller.fetchMe(user)));
  verify(fetchMe).execute(user);
 }
 @Test @DisplayName("updateAccount: retorna resposta do caso de uso")
 void updateAccountSuccess() {
  var user = UsersFixture.user(Role.ADMIN);
  var request = UserWriteFixture.updateRequest();
  var expected = UsersFixture.response(user);
  when(updateAccount.execute(user, request)).thenReturn(expected);
  var response = controller.update(user, request);
  assertEquals(200, response.getStatusCode().value());
  assertEquals(expected, response.getBody());
  verify(updateAccount).execute(user, request);
 }
 @Test @DisplayName("updateAccount: propaga erro do caso de uso")
 void updateAccountError() {
  var user = UsersFixture.user(Role.ADMIN);
  var request = UserWriteFixture.updateRequest();
  var error = new UserNotFoundExceptions();
  when(updateAccount.execute(user, request)).thenThrow(error);
  assertSame(error, assertThrows(UserNotFoundExceptions.class, () -> controller.update(user, request)));
  verify(updateAccount).execute(user, request);
 }
 @Test @DisplayName("changePrefecture: retorna resposta do caso de uso")
 void changePrefectureSuccess() {
  var user = UsersFixture.user(Role.ADMIN);
  var id = user.getPrefecture().getId();
  var expected = UsersFixture.response(user);
  when(changePrefecture.execute(id, user)).thenReturn(expected);
  var response = controller.changePrefecture(id, user);
  assertEquals(200, response.getStatusCode().value());
  assertEquals(expected, response.getBody());
  verify(changePrefecture).execute(id, user);
 }
 @Test @DisplayName("changePrefecture: propaga erro do caso de uso")
 void changePrefectureError() {
  var user = UsersFixture.user(Role.ADMIN);
  var id = user.getPrefecture().getId();
  var error = new UserNotFoundExceptions();
  when(changePrefecture.execute(id, user)).thenThrow(error);
  assertSame(error, assertThrows(UserNotFoundExceptions.class, () -> controller.changePrefecture(id, user)));
  verify(changePrefecture).execute(id, user);
 }
}
