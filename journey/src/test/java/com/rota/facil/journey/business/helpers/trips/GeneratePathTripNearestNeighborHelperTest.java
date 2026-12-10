package com.rota.facil.journey.business.helpers.trips;

import com.rota.facil.client.http.controllers.OSRMHttpClient;
import com.rota.facil.client.http.dto.response.osrm.*;
import com.rota.facil.journey.business.helpers.NormalizeCoordinatesHelper;
import com.rota.facil.journey.domain.TripOrientation;
import com.rota.facil.journey.http.exceptions.TripPathCalculationException;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.places.persistence.entitites.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeneratePathTripNearestNeighborHelperTest {
    @Mock OSRMHttpClient osrm;
    private final NormalizeCoordinatesHelper normalizer = new NormalizeCoordinatesHelper();
    private GeneratePathTripNearestNeighborHelper helper() { return new GeneratePathTripNearestNeighborHelper(normalizer, osrm); }

    @Test void shouldSelectNearestWithinEachGroupAndReverseGroupsForReturn() {
        double[][] distances = {{0,1,4,2,3},{1,0,3,4,5},{4,3,0,6,7},{2,4,6,0,1},{3,5,7,1,0}};
        var path = new ArrayList<Integer>();
        assertEquals(11, helper().execute(distances, 2, 2, TripOrientation.GOING, path));
        assertEquals(List.of(0,1,2,3,4), path);
        assertEquals(11, helper().execute(distances, 2, 2, TripOrientation.RETURN, path));
        assertEquals(List.of(0,3,4,1,2), path);
    }

    @Test void shouldRespectDirectedDistancesAndAllowCoincidentStops() {
        var path = new ArrayList<Integer>();
        assertEquals(7, helper().execute(new double[][]{{0,0,100},{30,0,7},{50,6,0}}, 1, 1, TripOrientation.GOING, path));
        assertEquals(List.of(0,1,2), path);
    }

    @Test void shouldRejectMalformedOrUnreachableMatricesWithoutPublishingPartialPath() {
        var path = new ArrayList<Integer>(List.of(42));
        for (double[][] matrix : new double[][][]{null, {{0}}, {{0,1},null}, {{0,-1},{1,0}},
                {{0,Double.NaN},{1,0}}, {{0,Double.POSITIVE_INFINITY},{1,0}}}) {
            assertThrows(TripPathCalculationException.class, () -> helper().execute(matrix,1,0,TripOrientation.GOING,path));
            assertEquals(List.of(42), path);
        }
    }

    @ParameterizedTest @EnumSource(TripOrientation.class)
    void shouldBuildGeometryRequestInLegOrderAndKeepUnits(TripOrientation orientation) {
        var trip = TripEntity.builder().latitude(-6.0).longitude(-38.0).build();
        var point = BoardPointEntity.builder().name("Ponto").latitude(-6.1).longitude(-38.1).build();
        var institution = InstitutionEntity.builder().name("Escola").latitude(-6.2).longitude(-38.2).build();
        when(osrm.fetchDijkstraTable("-38.0,-6.0;-38.1,-6.1;-38.2,-6.2")).thenReturn(
                new DijkstraCoordinatesOSRMResponse("Ok",new double[][]{{0,1000,2000},{1000,0,3000},{2000,3000,0}}));
        String coordinates = orientation == TripOrientation.GOING
                ? "-38.0,-6.0;-38.1,-6.1;-38.2,-6.2" : "-38.0,-6.0;-38.2,-6.2;-38.1,-6.1";
        var geometry = new double[][]{{-38,-6},{-38.1,-6.1},{-38.2,-6.2}};
        when(osrm.fetchWayPointsGeometries(coordinates)).thenReturn(new WayPointsGeometriesOSRMResponse("Ok",List.of(
                new WayPointsGeometriesRoutesOSRMResponse(new WayPointsGeometriesRoutesGeometryOSRMResponse(geometry,"LineString"),4000,1800))));
        helper().execute(List.of(institution),List.of(point),trip,orientation);
        assertEquals(orientation == TripOrientation.GOING ? "Ponto -> Escola" : "Escola -> Ponto", trip.getWayPointSequence());
        assertEquals(orientation == TripOrientation.GOING ? 4 : 5, trip.getDistanceTravelEstimated());
        assertEquals(0.5, trip.getDurationEstimated());
        assertSame(geometry, trip.getPath());
    }

    @Test void shouldRejectEmptyStopsAndInvalidCoordinatesBeforeCallingMaps() {
        var trip = TripEntity.builder().latitude(-6.0).longitude(-38.0).build();
        assertThrows(TripPathCalculationException.class, () -> helper().execute(List.of(),List.of(),trip,TripOrientation.RETURN));
        var point = BoardPointEntity.builder().latitude(200.0).longitude(-38.1).build();
        var institution = InstitutionEntity.builder().latitude(-6.2).longitude(-38.2).build();
        assertThrows(TripPathCalculationException.class, () -> helper().execute(List.of(institution),List.of(point),trip,TripOrientation.GOING));
        verifyNoInteractions(osrm);
    }

    @Test void shouldKeepPreviousPathWhenMapsReturnsNoRoutes() {
        var trip = TripEntity.builder().latitude(-6.0).longitude(-38.0).wayPointSequence("Anterior").build();
        var point = BoardPointEntity.builder().latitude(-6.1).longitude(-38.1).build();
        var institution = InstitutionEntity.builder().latitude(-6.2).longitude(-38.2).build();
        when(osrm.fetchDijkstraTable(anyString())).thenReturn(new DijkstraCoordinatesOSRMResponse("Ok",new double[][]{{0,1,2},{1,0,1},{2,1,0}}));
        when(osrm.fetchWayPointsGeometries(anyString())).thenReturn(new WayPointsGeometriesOSRMResponse("Ok",List.of()));
        assertThrows(TripPathCalculationException.class, () -> helper().execute(List.of(institution),List.of(point),trip,TripOrientation.GOING));
        assertEquals("Anterior",trip.getWayPointSequence());
        assertNull(trip.getPath());
    }
}
