package com.rota.facil.journey.persistence.repositories;

import com.rota.facil.journey.domain.Progress;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TripRepository extends JpaRepository<TripEntity, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TripEntity t WHERE t.id = :tripId AND t.active = true")
    Optional<TripEntity> findByIdForUpdate(@Param("tripId") UUID tripId);

    long countByPrefectureIdAndActiveTrue(UUID prefectureId);

    long countByPrefectureIdAndActualStatus(UUID prefectureId, Progress actualStatus);

    @Query("""
        SELECT t FROM TripEntity t
        WHERE t.route.id = :routeId
        AND t.prefectureId = :prefectureId
        AND t.actualStatus IN (
            com.rota.facil.journey.domain.Progress.RETURN_FINISHED,
            com.rota.facil.journey.domain.Progress.CANCELLED
        )
        ORDER BY t.createdAt DESC
    """)
    List<TripEntity> findAllCompletedOrCancelledByRouteIdAndPrefectureId(
            @Param("routeId") UUID routeId,
            @Param("prefectureId") UUID prefectureId
    );

    @Query(value = """
        SELECT t.* FROM trips_tb t
        WHERE t.trip_id = :tripId
        AND ST_DWithin(t.geom, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography, 30)
    """, nativeQuery = true)
    TripEntity findTripByLatitudeAndLongitude(@Param("tripId") UUID tripId, @Param("latitude") Double latitude, @Param("longitude") Double longitude);

    @Modifying(clearAutomatically = true)
    @Query("""
        UPDATE TripEntity t
        SET t.actualStatus = com.rota.facil.journey.domain.Progress.CANCELLED,
            t.reasonOfCancellation = :reason
        WHERE t.prefectureId = :prefectureId
        AND t.actualStatus NOT IN (
            com.rota.facil.journey.domain.Progress.CANCELLED,
            com.rota.facil.journey.domain.Progress.RETURN_FINISHED
        )
    """)
    void cancelAllPendingByPrefectureId(
            @Param("prefectureId") UUID prefectureId,
            @Param("reason") String reason
    );

    @Query("""
        SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END
        FROM TripEntity t
        JOIN t.route r
        JOIN r.boardPoints boardPointRoute
        WHERE boardPointRoute.boardPoint.id = :boardPointId
        AND t.actualStatus IN (
            com.rota.facil.journey.domain.Progress.STARTED,
            com.rota.facil.journey.domain.Progress.STARTED_FINISHED,
            com.rota.facil.journey.domain.Progress.RETURN_STARTED,
            com.rota.facil.journey.domain.Progress.INSTITUTION_ARRIVAL,
            com.rota.facil.journey.domain.Progress.BOARD_POINT_ARRIVAL
        )
    """)
    boolean existsInProgressTripByBoardPointId(@Param("boardPointId") UUID boardPointId);

    @Query("""
        SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END
        FROM TripEntity t
        JOIN t.route r
        JOIN r.institutions institution
        WHERE institution.id = :institutionId
        AND t.actualStatus IN (
            com.rota.facil.journey.domain.Progress.STARTED,
            com.rota.facil.journey.domain.Progress.STARTED_FINISHED,
            com.rota.facil.journey.domain.Progress.RETURN_STARTED,
            com.rota.facil.journey.domain.Progress.INSTITUTION_ARRIVAL,
            com.rota.facil.journey.domain.Progress.BOARD_POINT_ARRIVAL
        )
    """)
    boolean existsInProgressTripByInstitutionId(@Param("institutionId") UUID institutionId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT t FROM TripEntity t
        WHERE t.id = :tripId
        AND t.prefectureId = :prefectureId
        AND t.vehicle.driver.id = :driverId
    """)
    Optional<TripEntity> findTripByIdAndPrefectureIdAndDriverId(
            @Param("tripId") UUID tripId,
            @Param("prefectureId") UUID prefectureId,
            @Param("driverId") UUID driverId
    );

    Optional<TripEntity> findTripByIdAndPrefectureId(UUID tripId, UUID prefectureId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TripEntity t WHERE t.id = :tripId AND t.prefectureId = :prefectureId")
    Optional<TripEntity> findByIdAndPrefectureIdForUpdate(@Param("tripId") UUID tripId, @Param("prefectureId") UUID prefectureId);

    @Query("""
        SELECT b FROM TripEntity t
        INNER JOIN t.route r
        INNER JOIN r.boardPoints rb
        INNER JOIN rb.boardPoint b
        WHERE t.id = :tripId
        AND b.id = :boardPointId 
    """)
    Optional<BoardPointEntity> findBoardPointByIdAndBoardPointId(@Param("tripId") UUID tripId, @Param("boardPointId") UUID boardPointId);

    @Query("""
        SELECT i FROM TripEntity t
        INNER JOIN t.route r
        INNER JOIN r.institutions ri
        INNER JOIN ri.institution i
        WHERE t.id = :tripId
        AND i.id = :institutionId
    """)
    Optional<InstitutionEntity> findInstitutionByIdAndInstitutionId(@Param("tripId") UUID tripId, @Param("institutionId") UUID institutionId);

    @Query(value = """
        SELECT i.* FROM trips_tb t
        INNER JOIN routes_tb r USING(route_id)
        INNER JOIN routes_institutions_tb ri USING(route_id)
        INNER JOIN institutions_tb i USING(institution_id)
        WHERE t.trip_id = :tripId
        AND ST_DWithin(i.geom, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography, 30)
        AND i.active = true
        ORDER BY ST_Distance(i.geom, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography), i.institution_id
    """, nativeQuery = true)
    List<InstitutionEntity> findInstitutionsByIdAndCoordinates(@Param("tripId") UUID tripId, @Param("latitude") Double latitude, @Param("longitude") Double longitude);

    @Query(value = """
        SELECT b.* FROM trips_tb t
        INNER JOIN routes_tb r USING(route_id)
        INNER JOIN routes_board_points_tb rb USING(route_id)
        INNER JOIN board_points_tb b USING(board_point_id)
        WHERE t.trip_id = :tripId
        AND ST_DWithin(b.geom, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography, 30)
        AND b.active = true
        ORDER BY ST_Distance(b.geom, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography), b.board_point_id
    """, nativeQuery = true)
    List<BoardPointEntity> findBoardPointsByIdAndCoordinates(@Param("tripId") UUID tripId, @Param("latitude") Double latitude, @Param("longitude") Double longitude);

    @Query("""
        SELECT t FROM TripEntity t
        INNER JOIN t.vehicle v
        INNER JOIN v.driver d
        WHERE d.id = :driverId
        AND t.prefectureId = :prefectureId
        AND t.createdAt = CURRENT DATE
        AND t.active IS TRUE
    """)
    List<TripEntity> findALLByDriverIdAndPrefectureId(@Param("driverId") UUID driverId, UUID prefectureId);

    @Query("""
        SELECT COUNT(t) FROM TripEntity t
        INNER JOIN t.route r
        INNER JOIN t.tripStatus ts
        WHERE r.id = :routeId
        AND ts.progress IN (com.rota.facil.journey.domain.Progress.STARTED)
        AND t.active IS TRUE
    """)
    int countTripsStartedByRouteId(@Param("routeId") UUID routeId);

    @EntityGraph(attributePaths = {
            "vehicle",
            "institutionsVisited",
            "boardPointsVisited",
            "ignoredBoardPoints",
            "ignoredInstitutions"
    })
    @Query("""  
        SELECT t FROM TripEntity t
        WHERE t.id = :tripId
        AND t.active IS TRUE
    """)
    Optional<TripEntity> findByIdWithDetails(@Param(value = "tripId") UUID tripId);

    @Query("""
        SELECT t FROM TripEntity t
        WHERE t.prefectureId = :prefectureId
        AND t.createdAt = CURRENT_DATE()
        AND t.active IS TRUE
    """)
    List<TripEntity> findAllTodayByPrefectureId(@Param(value = "prefectureId") UUID prefectureId);

    @Query("""
        SELECT t FROM TripEntity t
        WHERE t.prefectureId = :prefectureId
        AND t.createdAt = CURRENT_DATE()
        AND t.active IS TRUE
    """)
    Page<TripEntity> findAllPageTodayByPrefectureId(@Param(value = "prefectureId") UUID prefectureId, Pageable pageable);

    @Query("""
        SELECT CASE WHEN COUNT(t) > 0 THEN true ELSE false END
        FROM TripEntity t
        WHERE t.vehicle.id = :vehicleId
        AND t.route.id = :routeId
        AND t.prefectureId = :prefectureId
        AND t.createdAt = CURRENT_DATE
        AND t.active IS TRUE
        AND (t.actualStatus IS NULL OR t.actualStatus <> com.rota.facil.journey.domain.Progress.CANCELLED)
    """)
    boolean existsNonCancelledTodayByVehicleIdAndRouteIdAndPrefectureId(
            @Param("vehicleId") UUID vehicleId, @Param("routeId") UUID routeId, @Param("prefectureId") UUID prefectureId);
}
