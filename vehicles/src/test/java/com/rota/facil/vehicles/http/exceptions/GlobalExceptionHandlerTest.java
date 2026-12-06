package com.rota.facil.vehicles.http.exceptions;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import static com.rota.facil.vehicles.fixture.VehicleFixture.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import java.util.Map;
@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {
 @Mock HttpServletRequest request;
 @InjectMocks GlobalExceptionHandler handler;
 @Test void driverAlreadyHasVehicleExceptionReturnsExpectedBody() {
 var ex = new DriverAlreadyHasVehicleException();
 when(request.getRequestURI()).thenReturn("/vehicles");
 var response=handler.driverAlreadyHasVehicleException(request,ex);
 assertEquals(HttpStatus.BAD_REQUEST,response.getStatusCode());
 var body=(Map<?,?>) response.getBody();
 assertEquals(HttpStatus.BAD_REQUEST.value(),body.get("status"));
 assertEquals(HttpStatus.BAD_REQUEST.getReasonPhrase(),body.get("error"));
 assertEquals(ex.getMessage(),body.get("message"));
 assertEquals("/vehicles",body.get("path"));
 assertInstanceOf(java.time.LocalDateTime.class,body.get("timestamp"));
 }
 @Test void driverIsOnRouteExceptionReturnsExpectedBody() {
 var ex = new DriverIsOnRouteException();
 when(request.getRequestURI()).thenReturn("/vehicles");
 var response=handler.driverIsOnRouteException(request,ex);
 assertEquals(HttpStatus.BAD_REQUEST,response.getStatusCode());
 var body=(Map<?,?>) response.getBody();
 assertEquals(HttpStatus.BAD_REQUEST.value(),body.get("status"));
 assertEquals(HttpStatus.BAD_REQUEST.getReasonPhrase(),body.get("error"));
 assertEquals(ex.getMessage(),body.get("message"));
 assertEquals("/vehicles",body.get("path"));
 assertInstanceOf(java.time.LocalDateTime.class,body.get("timestamp"));
 }
 @Test void vehicleNotFoundExceptionReturnsExpectedBody() {
 var ex = new VehicleNotFoundException();
 when(request.getRequestURI()).thenReturn("/vehicles");
 var response=handler.vehicleNotFoundException(request,ex);
 assertEquals(HttpStatus.NOT_FOUND,response.getStatusCode());
 var body=(Map<?,?>) response.getBody();
 assertEquals(HttpStatus.NOT_FOUND.value(),body.get("status"));
 assertEquals(HttpStatus.NOT_FOUND.getReasonPhrase(),body.get("error"));
 assertEquals(ex.getMessage(),body.get("message"));
 assertEquals("/vehicles",body.get("path"));
 assertInstanceOf(java.time.LocalDateTime.class,body.get("timestamp"));
 }
}
