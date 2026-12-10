package com.rota.facil.journey.persistence.repositories;

import com.rota.facil.client.http.dto.request.heatMaps.PointRequest;
import com.rota.facil.journey.persistence.entities.TripEntity;
import com.rota.facil.journey.persistence.entities.TripUserEntity;
import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TripUserRepository extends JpaRepository<TripUserEntity, UUID> {
    @Query("""
        SELECT tu FROM TripUserEntity tu
        JOIN FETCH tu.trip t
        LEFT JOIN FETCH tu.student
        LEFT JOIN FETCH tu.boardPoint
        WHERE t.prefectureId = :prefectureId
        AND t.createdAt BETWEEN :startDate AND :endDate
        ORDER BY t.createdAt, t.name, tu.student.name
    """)
    List<TripUserEntity> findAllForDailyPresenceReport(
            @Param("prefectureId") UUID prefectureId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
    boolean existsByTripId(UUID tripId);

    boolean existsByTripIdAndGoingTrue(UUID tripId);

    @Query("SELECT CASE WHEN COUNT(tu) > 0 THEN true ELSE false END FROM TripUserEntity tu WHERE tu.trip.id = :tripId AND tu.return_ = true")
    boolean existsReturningStudents(@Param("tripId") UUID tripId);

    List<TripUserEntity> findAllByTripId(UUID tripId);

    @Query(value = """
        SELECT tu.* FROM trips_users_tb tu
        INNER JOIN trips_tb t USING(trip_id)
        INNER JOIN user_tb u USING(user_id)
        WHERE t.trip_id = :tripId
        AND u.id = :userId
        AND ST_DWithin(t.geom, ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography, 30)
    """, nativeQuery = true)
    Optional<TripUserEntity> findTripNotStartedByLatitudeAndLongitude(@Param("tripId") UUID tripId, @Param("latitude") Double latitude, @Param("longitude") Double longitude, @Param("userId") UUID userId);

    @Query("""
        SELECT COUNT(tu)
        FROM TripUserEntity tu
        WHERE tu.trip.id = :tripId
        AND tu.going = :going
        AND tu.return_ = :return_
    """)
    Long countStudentsToGoTrip(
            @Param("tripId") UUID tripId,
            @Param("going") boolean going,
            @Param("return_") boolean return_
    );

    @Query("""
        SELECT DISTINCT tu.boardPoint
        FROM TripUserEntity tu
        WHERE tu.trip.id = :tripId
        AND tu.going IS TRUE
    """)
    List<BoardPointEntity> findAllBoardPointByTripIdOfStudentsGoing(@Param("tripId") UUID tripId);

    @Query("""
        SELECT DISTINCT tu.boardPoint
        FROM TripUserEntity tu
        WHERE tu.trip.id = :tripId
        AND tu.return_ IS TRUE
    """)
    List<BoardPointEntity> findAllBoardPointByTripIdOfStudentsReturn(@Param("tripId") UUID tripId);

    @Query("""
        SELECT DISTINCT tu.institution
        FROM TripUserEntity tu
        WHERE tu.trip.id = :tripId
        AND tu.going IS TRUE
    """)
    List<InstitutionEntity> findAllInstitutionsByTripIdOfStudentsGoing(@Param("tripId") UUID tripId);

    @Query("""
        SELECT DISTINCT tu.institution
        FROM TripUserEntity tu
        WHERE tu.trip.id = :tripId
        AND tu.return_ IS TRUE
    """)
    List<InstitutionEntity> findAllInstitutionsByTripIdOfStudentsReturn(@Param("tripId") UUID tripId);

    @Modifying
    @Query("""
        UPDATE TripUserEntity tu
        SET tu.presence = Presence.ABSENT
        WHERE tu.presence = Presence.PENDING
        AND tu.trip.id = :tripId
    """)
    void setAbsentsGoingStudentsByTripId(@Param("tripId") UUID tripId);

    @Query("""
        SELECT t FROM TripUserEntity tu
        INNER JOIN tu.trip t
        INNER JOIN tu.student s
        WHERE s.id = :studentId
        AND t.prefectureId = :prefectureId
        AND t.createdAt = CURRENT DATE
           
    """)
    List<TripEntity> findAllTripsByStudentIdAndPrefectureId(UUID studentId, UUID prefectureId);

    @Query("""
        SELECT tu FROM TripUserEntity tu
        INNER JOIN tu.trip t
        INNER JOIN t.vehicle v
        INNER JOIN v.driver d
        WHERE d.id = :driverId
        AND t.id = :tripId
        AND t.prefectureId = :prefectureId
    """)
    List<TripUserEntity> findAllByTripIdAndDriverIdAndPrefectureId(@Param("tripId") UUID tripId, @Param("driverId") UUID driverId, @Param("prefectureId") UUID prefectureId);

    @Query("""
        SELECT new com.rota.facil.client.http.dto.request.heatMaps.PointRequest(
                b.latitude,
                b.longitude
            )
        FROM TripUserEntity tu
        INNER JOIN tu.boardPoint b
        INNER JOIN tu.trip t
        WHERE t.route.id = :routeId
        AND t.actualStatus = com.rota.facil.journey.domain.Progress.RETURN_FINISHED
    """)
    List<PointRequest> findAllStudentsBoardPointsPointsSelectByRouteId(@Param(value = "routeId") UUID routeId);

    @Query("""
        SELECT DISTINCT tu FROM TripUserEntity tu
        INNER JOIN tu.trip t
        WHERE (t.actualStatus != com.rota.facil.journey.domain.Progress.CANCELLED AND t.actualStatus != com.rota.facil.journey.domain.Progress.NOT_STARTED)
    """)
    Optional<TripUserEntity> findStartedByUserId(@Param(value = "userId") UUID userId);

    @Query("""
        SELECT tu FROM TripUserEntity tu
        INNER JOIN tu.student s
        INNER JOIN tu.trip t
        WHERE s.id = :userId
        AND t.id = :tripId
    """)
    Optional<TripUserEntity> findByTripIdAndUserId(@Param(value = "tripId") UUID tripId, @Param(value = "userId") UUID userId);

    @Modifying
    @Query("""
        UPDATE TripUserEntity tu
        SET tu.student.status = com.rota.facil.users.domain.UserStatus.ON_ROUTE,
            tu.student.trips = tu.student.trips + 1
        WHERE tu.trip.id = :tripId
    """)
    void increateTripsAndMoveToOnRouteStudentsByTripId(@Param(value = "tripId") UUID tripId);

    @Modifying
    @Query("""
        UPDATE TripUserEntity tu
        SET tu.student.completedTrips = tu.student.completedTrips + 1
        WHERE tu.trip.id = :tripId
    """)
    void increaseCompletedTripsForStudentsByTripId(@Param(value = "tripId") UUID tripId);
}
