package com.rota.facil.journey.http.exceptions;

import org.junit.jupiter.api.Test;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    @Test void shouldReturnNotFoundForMissingRoute() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/journey/routes/1");
        var exception = new RouteNotFoundException();
        assertResponse(handler.routeNotFoundException(request, exception), HttpStatus.NOT_FOUND, request, exception);
    }
    @Test void shouldReturnBadRequestForInvalidTripCreation() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn("/journey/trips");
        var exception = new CreateTripException("Viagem invalida");
        assertResponse(handler.createTripException(request, exception), HttpStatus.BAD_REQUEST, request, exception);
    }
    private void assertResponse(ResponseEntity<Object> response, HttpStatus status, HttpServletRequest request, Exception exception) {
        assertEquals(status, response.getStatusCode());
        Map<?, ?> body = assertInstanceOf(Map.class, response.getBody());
        assertEquals(status.value(), body.get("status"));
        assertEquals(status.getReasonPhrase(), body.get("error"));
        assertEquals(request.getRequestURI(), body.get("path"));
        assertEquals(exception.getMessage(), body.get("message"));
        assertInstanceOf(LocalDateTime.class, body.get("timestamp"));
    }
}
