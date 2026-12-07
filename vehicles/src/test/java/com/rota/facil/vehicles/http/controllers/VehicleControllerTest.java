package com.rota.facil.vehicles.http.controllers;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import static com.rota.facil.vehicles.fixture.VehicleFixture.*;
import com.rota.facil.vehicles.business.useCases.vehicles.*;
import com.rota.facil.vehicles.http.dto.request.vehicles.*;
import com.rota.facil.vehicles.http.dto.response.vehicles.*;
import com.rota.facil.vehicles.http.exceptions.VehicleNotFoundException;
import com.rota.facil.vehicles.domain.*;
import org.springframework.http.HttpStatus;
import java.util.List;
@ExtendWith(MockitoExtension.class)
class VehicleControllerTest {
 @InjectMocks VehicleController controller;
 @Mock CreateVehicleUseCase createVehicle;
 @Mock FetchVehicleUseCase fetchVehicle;
 @Mock FetchVehicleByDriverUseCase fetchVehicleByDriver;
 @Mock ListVehiclesUseCase listVehicles;
 @Mock ChangeDriverOfVehicleUseCase changeDriverOfVehicle;
 @Mock DeleteVehicleUseCase deleteVehicle;
 @Mock UpdateVehicleUseCase updateVehicle;
 @Test void createReturnsResponse() {
 var user = driver(); var id = UUID.randomUUID(); var request = new CreateVehicleRequest(user.getId(),40L,"ABC1D23",VehicleType.BUS);
 var expected = new CreateVehicleResponse(id,null,PREFECTURE_ID,40L,"ABC1D23",true,VehicleType.BUS,VehicleStatus.OUT_OF_OPERATION,"2026-01-01");
 when(createVehicle.execute(request,user)).thenReturn(expected);
 var result = controller.createVehicle(request,user);
 assertEquals(HttpStatus.CREATED, result.getStatusCode());
 assertEquals(expected,result.getBody());
 verify(createVehicle).execute(request,user);
 }
 @Test void createPropagatesFailure() {
 var user = driver(); var id = UUID.randomUUID(); var request = new CreateVehicleRequest(user.getId(),40L,"ABC1D23",VehicleType.BUS);
 when(createVehicle.execute(request,user)).thenThrow(new VehicleNotFoundException());
 assertThrows(VehicleNotFoundException.class, () -> controller.createVehicle(request,user));
 verify(createVehicle).execute(request,user);
 }
 @Test void fetchReturnsResponse() {
 var user = driver(); var id = UUID.randomUUID(); 
 var expected = new FetchVehicleResponse(id,null,PREFECTURE_ID,40L,"ABC1D23",true,VehicleStatus.OUT_OF_OPERATION,VehicleType.BUS,null);
 when(fetchVehicle.execute(id,user)).thenReturn(expected);
 var result = controller.fetchVehicle(id,user);
 assertEquals(HttpStatus.OK, result.getStatusCode());
 assertEquals(expected,result.getBody());
 verify(fetchVehicle).execute(id,user);
 }
 @Test void fetchPropagatesFailure() {
 var user = driver(); var id = UUID.randomUUID(); 
 when(fetchVehicle.execute(id,user)).thenThrow(new VehicleNotFoundException());
 assertThrows(VehicleNotFoundException.class, () -> controller.fetchVehicle(id,user));
 verify(fetchVehicle).execute(id,user);
 }
 @Test void fetchByDriverReturnsResponse() {
 var user = driver(); var id = UUID.randomUUID(); 
 var expected = new VehicleResponse(id,null,PREFECTURE_ID,40L,"ABC1D23",true,VehicleStatus.OUT_OF_OPERATION,VehicleType.BUS,null);
 when(fetchVehicleByDriver.execute(user,id)).thenReturn(expected);
 var result = controller.fetchVehicleByDriver(user,id);
 assertEquals(HttpStatus.OK, result.getStatusCode());
 assertEquals(expected,result.getBody());
 verify(fetchVehicleByDriver).execute(user,id);
 }
 @Test void fetchByDriverPropagatesFailure() {
 var user = driver(); var id = UUID.randomUUID(); 
 when(fetchVehicleByDriver.execute(user,id)).thenThrow(new VehicleNotFoundException());
 assertThrows(VehicleNotFoundException.class, () -> controller.fetchVehicleByDriver(user,id));
 verify(fetchVehicleByDriver).execute(user,id);
 }
 @Test void listReturnsResponse() {
 var user = driver(); var id = UUID.randomUUID(); 
 var expected = List.of(new ListVehicleResponse(id,null,PREFECTURE_ID,40L,"ABC1D23",true,VehicleStatus.OUT_OF_OPERATION,VehicleType.BUS,null));
 when(listVehicles.execute(user)).thenReturn(expected);
 var result = controller.listVehicles(user);
 assertEquals(HttpStatus.OK, result.getStatusCode());
 assertEquals(expected,result.getBody());
 verify(listVehicles).execute(user);
 }
 @Test void listPropagatesFailure() {
 var user = driver(); var id = UUID.randomUUID(); 
 when(listVehicles.execute(user)).thenThrow(new VehicleNotFoundException());
 assertThrows(VehicleNotFoundException.class, () -> controller.listVehicles(user));
 verify(listVehicles).execute(user);
 }
 @Test void changeDriverReturnsResponse() {
 var user = driver(); var id = UUID.randomUUID(); var request = new ChangeDriverOfVehicleRequest(user.getId());
 var expected = new VehicleResponse(id,null,PREFECTURE_ID,40L,"ABC1D23",true,VehicleStatus.OUT_OF_OPERATION,VehicleType.BUS,null);
 when(changeDriverOfVehicle.execute(user,id,request)).thenReturn(expected);
 var result = controller.ChangeDriver(user,id,request);
 assertEquals(HttpStatus.OK, result.getStatusCode());
 assertEquals(expected,result.getBody());
 verify(changeDriverOfVehicle).execute(user,id,request);
 }
 @Test void changeDriverPropagatesFailure() {
 var user = driver(); var id = UUID.randomUUID(); var request = new ChangeDriverOfVehicleRequest(user.getId());
 when(changeDriverOfVehicle.execute(user,id,request)).thenThrow(new VehicleNotFoundException());
 assertThrows(VehicleNotFoundException.class, () -> controller.ChangeDriver(user,id,request));
 verify(changeDriverOfVehicle).execute(user,id,request);
 }
 @Test void updateReturnsResponse() {
 var user = driver(); var id = UUID.randomUUID(); var request = new UpdateVehicleRequest(user.getId(),40L,"ABC1D23",VehicleStatus.OUT_OF_OPERATION);
 var expected = new UpdateVehicleResponse(id,null,PREFECTURE_ID,40L,"ABC1D23",true,VehicleStatus.OUT_OF_OPERATION,VehicleType.BUS,null);
 when(updateVehicle.execute(id,request,user)).thenReturn(expected);
 var result = controller.updateVehicle(id,request,user);
 assertEquals(HttpStatus.OK, result.getStatusCode());
 assertEquals(expected,result.getBody());
 verify(updateVehicle).execute(id,request,user);
 }
 @Test void updatePropagatesFailure() {
 var user = driver(); var id = UUID.randomUUID(); var request = new UpdateVehicleRequest(user.getId(),40L,"ABC1D23",VehicleStatus.OUT_OF_OPERATION);
 when(updateVehicle.execute(id,request,user)).thenThrow(new VehicleNotFoundException());
 assertThrows(VehicleNotFoundException.class, () -> controller.updateVehicle(id,request,user));
 verify(updateVehicle).execute(id,request,user);
 }
 @Test void deleteReturnsNoContent() {
 var user=driver(); var id=UUID.randomUUID();
 var result=controller.deleteVehicle(id,user);
 assertEquals(HttpStatus.NO_CONTENT,result.getStatusCode()); assertNull(result.getBody());
 verify(deleteVehicle).execute(id,user);
 }
 @Test void deletePropagatesFailure() {
 var user=driver(); var id=UUID.randomUUID();
 doThrow(new VehicleNotFoundException()).when(deleteVehicle).execute(id,user);
 assertThrows(VehicleNotFoundException.class,()->controller.deleteVehicle(id,user));
 verify(deleteVehicle).execute(id,user);
 }
}
