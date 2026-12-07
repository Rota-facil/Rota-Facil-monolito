package com.rota.facil.prefectures.http.exceptions;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.http.HttpStatus;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class GlobalExceptionHandlerTest {
 private final GlobalExceptionHandler handler=new GlobalExceptionHandler();
 @Test void prefectureNotFound(){
 var request=mock(HttpServletRequest.class); when(request.getRequestURI()).thenReturn("/prefectures/test");
 var ex=new PrefectureNotFoundExceptions(); var result=handler.prefectureNotFoundException(request,ex);
 assertEquals(HttpStatus.NOT_FOUND,result.getStatusCode()); var body=(Map<?,?>)result.getBody();
 assertEquals(404,body.get("status")); assertEquals(ex.getMessage(),body.get("message")); assertEquals("/prefectures/test",body.get("path")); assertEquals("Not Found",body.get("error")); assertNotNull(body.get("timestamp"));
 }
 @Test void applicationNotFound(){
 var request=mock(HttpServletRequest.class); when(request.getRequestURI()).thenReturn("/prefecture-applications/test");
 var ex=new PrefectureApplicationNotFoundException(); var result=handler.prefectureApplicationNotFoundException(request,ex);
 assertEquals(HttpStatus.NOT_FOUND,result.getStatusCode()); var body=(Map<?,?>)result.getBody();
 assertEquals(404,body.get("status")); assertEquals(ex.getMessage(),body.get("message")); assertEquals("/prefecture-applications/test",body.get("path")); assertEquals("Not Found",body.get("error")); assertNotNull(body.get("timestamp"));
 }
}
