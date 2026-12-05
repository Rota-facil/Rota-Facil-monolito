package com.rota.facil.client.http.controllers;


import com.rota.facil.client.http.dto.response.heatMaps.HeatpMapResponse;
import com.rota.facil.client.http.dto.request.intelligence.RouteContentRequest;
import com.rota.facil.client.http.dto.response.intelligence.RouteInterpretationResponse;
import com.rota.facil.client.http.dto.request.heatMaps.RouteHeatMapRequest;
import com.rota.facil.client.http.dto.request.intelligence.RadarAgentRequest;
import com.rota.facil.client.http.dto.response.intelligence.RadarAgentResponse;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.PostExchange;

public interface IntelligenceHttpClient {
    @PostExchange("intelligence/agent/radar")
    RadarAgentResponse askRadarAgent(@RequestBody RadarAgentRequest request);

    @PostExchange("/intelligence/route/heat-map")
    HeatpMapResponse generateHeatMapRoute(@RequestBody RouteHeatMapRequest request);

    @PostExchange("/intelligence/route/interpretation")
    RouteInterpretationResponse generateRouteInterpretation(@RequestBody RouteContentRequest request);
}
