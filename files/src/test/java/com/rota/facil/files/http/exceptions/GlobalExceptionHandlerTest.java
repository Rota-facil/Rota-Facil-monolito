package com.rota.facil.files.http.exceptions;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.springframework.mock.web.MockHttpServletRequest;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    @Test void shouldReturnNotFound() {
        var request = new MockHttpServletRequest();
        request.setRequestURI("/files/test");
        var result = handler.fileNotFoundException(request, new FileNotFoundException("missing"));
        assertEquals(404, result.getStatusCode().value());
        var body = (Map<?, ?>) result.getBody();
        assertEquals("missing", body.get("message"));
        assertEquals("/files/test", body.get("path"));
    }
    @Test void shouldReturnBadRequest() {
        var request = new MockHttpServletRequest();
        request.setRequestURI("/files/test");
        var result = handler.invalidFileException(request, new InvalidFileException("invalid"));
        assertEquals(400, result.getStatusCode().value());
        var body = (Map<?, ?>) result.getBody();
        assertEquals("invalid", body.get("message"));
        assertEquals(400, body.get("status"));
    }
}
