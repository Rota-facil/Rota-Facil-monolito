package com.rota.facil.places.http.exceptions;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.*;
import com.rota.facil.places.fixture.PlacesFixture;
import org.springframework.mock.web.MockHttpServletRequest;
class GlobalExceptionHandlerTest { final GlobalExceptionHandler handler=new GlobalExceptionHandler();
@Test void boardPointMissing(){ var req=new MockHttpServletRequest(); req.setRequestURI("/places/board-points/1"); var ex=new BoardPointNotFoundException(); var result=handler.boardPointNotFoundException(req,ex); assertEquals(404,result.getStatusCode().value()); var body=(Map<?,?>)result.getBody(); assertEquals(ex.getMessage(),body.get("message")); assertEquals(req.getRequestURI(),body.get("path")); assertEquals(404,body.get("status")); assertNotNull(body.get("timestamp")); }
@Test void institutionMissing(){ var req=new MockHttpServletRequest(); req.setRequestURI("/places/institutions/1"); var ex=new InstitutionNotFoundException(); var result=handler.institutionNotFoundException(req,ex); assertEquals(404,result.getStatusCode().value()); var body=(Map<?,?>)result.getBody(); assertEquals(ex.getMessage(),body.get("message")); assertEquals(req.getRequestURI(),body.get("path")); assertEquals(404,body.get("status")); assertNotNull(body.get("timestamp")); }}