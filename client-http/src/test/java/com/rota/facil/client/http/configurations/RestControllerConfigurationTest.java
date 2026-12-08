package com.rota.facil.client.http.configurations;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;
import com.rota.facil.client.http.dto.request.intelligence.RadarAgentRequest;
import com.rota.facil.client.http.dto.request.heatMaps.RouteHeatMapRequest;
import com.rota.facil.client.http.dto.request.intelligence.RouteContentRequest;
import java.util.List;
import java.util.UUID;
import java.time.LocalTime;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class RestControllerConfigurationTest {
    private RestControllerConfiguration configuration() {
        var config = new RestControllerConfiguration();
        ReflectionTestUtils.setField(config, "intelligenceBaseUrl", "https://intelligence.example.test");
        ReflectionTestUtils.setField(config, "osrmBaseUrl", "https://osrm.example.test");
        ReflectionTestUtils.setField(config, "mcpAiApiKey", "test-osrm");
        ReflectionTestUtils.setField(config, "intelligenceInternalApiKey", "test-intelligence");
        return config;
    }

    @Test void shouldCreateOsrmProxy() {
        assertNotNull(configuration().osrmHttpClient(RestClient.builder(), new ObjectMapper()));
    }
    @Test void shouldCreateIntelligenceProxy() {
        assertNotNull(configuration().intelligenceController(RestClient.builder(), new ObjectMapper()));
    }
    @Test void shouldExtractNestedError() {
        assertEquals("Invalid coordinates", ReflectionTestUtils.invokeMethod(configuration(), "extractErrorMessage", "{\"detail\":{\"message\":\"Invalid coordinates\"}}", new ObjectMapper()));
    }
    @Test void shouldExtractRootError() {
        assertEquals("Invalid", ReflectionTestUtils.invokeMethod(configuration(), "extractErrorMessage", "{\"message\":\"Invalid\"}", new ObjectMapper()));
    }
    @Test void shouldPreservePlainTextError() {
        assertEquals("Unavailable", ReflectionTestUtils.invokeMethod(configuration(), "extractErrorMessage", "Unavailable", new ObjectMapper()));
    }
    @Test void shouldHandleBlankError() {
        assertEquals("Erro ao processar requisicao", ReflectionTestUtils.invokeMethod(configuration(), "extractErrorMessage", " ", new ObjectMapper()));
    }
    @Test void shouldHandleNullError() {
        assertEquals("Erro ao processar requisicao", ReflectionTestUtils.invokeMethod(configuration(), "extractErrorMessage", null, new ObjectMapper()));
    }

}
