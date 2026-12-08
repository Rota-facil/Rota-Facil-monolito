package com.rota.facil.client.http.controllers;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;
import com.rota.facil.client.http.dto.request.intelligence.*;
import com.rota.facil.client.http.dto.request.heatMaps.*;
import java.util.List;
import java.util.UUID;
import java.time.LocalTime;

class IntelligenceHttpClientTest {
    @Test void shouldAskRadarAgent() {
        var builder = RestClient.builder().baseUrl("https://intelligence.example.test/");
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(builder.build())).build().createClient(IntelligenceHttpClient.class);
        server.expect(requestTo("https://intelligence.example.test/intelligence/agent/radar"))
            .andExpect(method(HttpMethod.POST)).andExpect(jsonPath("$.question").value("Question"))
            .andRespond(withSuccess("{\"id\":\"r1\",\"answer\":\"Answer\"}", MediaType.APPLICATION_JSON));
        var result = client.askRadarAgent(new RadarAgentRequest("Question", null, List.of(), "test-token"));
        assertEquals("r1", result.id()); assertEquals("Answer", result.answer()); server.verify();
    }
    @Test void shouldGenerateHeatMap() {
        var builder = RestClient.builder().baseUrl("https://intelligence.example.test");
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(builder.build())).build().createClient(IntelligenceHttpClient.class);
        var id = UUID.randomUUID();
        server.expect(requestTo("https://intelligence.example.test/intelligence/route/heat-map"))
            .andExpect(method(HttpMethod.POST)).andExpect(jsonPath("$.routeId").value(id.toString()))
            .andRespond(withSuccess("{\"preSignedUrlHeatMap\":\"https://example.test/map\"}", MediaType.APPLICATION_JSON));
        var result = client.generateHeatMapRoute(new RouteHeatMapRequest(null, id, List.of(new PointRequest(1.0,2.0))));
        assertEquals("https://example.test/map", result.preSignedUrlHeatMap()); server.verify();
    }
    @Test void shouldGenerateInterpretation() {
        var builder = RestClient.builder().baseUrl("https://intelligence.example.test");
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(builder.build())).build().createClient(IntelligenceHttpClient.class);
        server.expect(requestTo("https://intelligence.example.test/intelligence/route/interpretation"))
            .andExpect(method(HttpMethod.POST)).andExpect(jsonPath("$.shift").value("MORNING"))
            .andRespond(withSuccess("{\"routeInterpretation\":\"Analysis\"}", MediaType.APPLICATION_JSON));
        var result = client.generateRouteInterpretation(new RouteContentRequest(LocalTime.of(7,0),LocalTime.of(8,0),LocalTime.of(12,0),LocalTime.of(13,0),"MORNING",List.of(),List.of(),List.of()));
        assertEquals("Analysis", result.routeInterpretation()); server.verify();
    }

}
