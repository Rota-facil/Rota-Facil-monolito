package com.rota.facil.client.http.dto.request.heatMaps;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import tools.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.UUID;

class RouteHeatMapRequestTest {
    @Test void shouldSerializeUserIdAndPoints() {
        var mapper = new ObjectMapper();
        var userId = UUID.randomUUID(); var prefectureId = UUID.randomUUID(); var routeId = UUID.randomUUID();
        var request = new RouteHeatMapRequest(new RouteHeatMapCurrentUserRequest(userId,prefectureId,"user@example.test","ADMIN"),routeId,List.of(new PointRequest(1.0,2.0)));
        var node = mapper.readTree(mapper.writeValueAsString(request));
        assertEquals(userId.toString(), node.path("currentUser").path("userId").asText());
        assertEquals(prefectureId.toString(), node.path("currentUser").path("prefectureId").asText());
        assertEquals(routeId.toString(), node.path("routeId").asText());
        assertEquals(1.0,node.path("points").get(0).path("latitude").asDouble());
        assertEquals(2.0,node.path("points").get(0).path("longitude").asDouble());
        assertFalse(node.path("currentUser").has("id"));
    }

}
