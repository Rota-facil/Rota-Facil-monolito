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

class OSRMHttpClientTest {
    @Test void shouldFetchDistanceTable() {
        var builder = RestClient.builder().baseUrl("https://osrm.example.test");
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(builder.build())).build().createClient(OSRMHttpClient.class);
        server.expect(requestTo("https://osrm.example.test/table/v1/driving/1%2C2?annotations=distance,duration"))
            .andExpect(method(HttpMethod.GET)).andRespond(withSuccess("{\"code\":\"Ok\",\"distances\":[[0,12],[12,0]]}", MediaType.APPLICATION_JSON));
        var result = client.fetchDijkstraTable("1,2");
        assertEquals("Ok", result.code());
        assertArrayEquals(new double[]{0,12}, result.distances()[0]);
        server.verify();
    }
    @Test void shouldFetchRouteGeometry() {
        var builder = RestClient.builder().baseUrl("https://osrm.example.test");
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(builder.build())).build().createClient(OSRMHttpClient.class);
        server.expect(requestTo("https://osrm.example.test/route/v1/driving/1%2C2?overview=full&geometries=geojson"))
            .andExpect(method(HttpMethod.GET)).andRespond(withSuccess("{\"code\":\"Ok\",\"routes\":[{\"geometry\":{\"coordinates\":[[1,2]],\"type\":\"LineString\"},\"distance\":12,\"duration\":3}]}", MediaType.APPLICATION_JSON));
        var result = client.fetchWayPointsGeometries("1,2");
        assertEquals("Ok", result.code());
        assertEquals(12.0, result.routes().getFirst().distance());
        assertEquals(3.0, result.routes().getFirst().duration());
        assertArrayEquals(new double[]{1,2}, result.routes().getFirst().geometry().coordinates()[0]);
        assertEquals("LineString", result.routes().getFirst().geometry().type());
        server.verify();
    }


    @Test void shouldPreserveUnreachableDistancesAsInfinity() {
        var mapper = new tools.jackson.databind.ObjectMapper();
        var result = mapper.readValue("{\"code\":\"Ok\",\"distances\":[[0,null],[12,0]]}",
                com.rota.facil.client.http.dto.response.osrm.DijkstraCoordinatesOSRMResponse.class);
        assertEquals(Double.POSITIVE_INFINITY, result.distances()[0][1]);
        assertEquals(12.0, result.distances()[1][0]);
    }

}
