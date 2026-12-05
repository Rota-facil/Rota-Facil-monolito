package com.rota.facil.journey.persistence.repositories;

import com.rota.facil.journey.domain.Progress;
import com.rota.facil.journey.persistence.entities.TripStatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.UUID;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TripStatusRepository extends JpaRepository<TripStatusEntity, UUID> {
    @Query("""
        SELECT ts FROM TripStatusEntity ts
        JOIN FETCH ts.trip t
        LEFT JOIN FETCH t.route
        LEFT JOIN FETCH t.vehicle v
        LEFT JOIN FETCH v.driver
        WHERE t.prefectureId = :prefectureId
        AND ts.progress = com.rota.facil.journey.domain.Progress.CANCELLED
        AND ts.createdAt >= :startDateTime
        AND ts.createdAt < :endDateTime
        ORDER BY ts.createdAt
    """)
    List<TripStatusEntity> findCancelledTripsForReport(
            @Param("prefectureId") UUID prefectureId,
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime
    );
    @Query("""
        SELECT COUNT(ts) > 0 FROM TripStatusEntity ts
        INNER JOIN ts.trip t
        WHERE t.id = :tripId
        AND ts.progress IN (:progress)
    """)
    boolean existsByTripIdAndProgress(@Param("tripId") UUID tripId, @Param("progress") Progress progress);
}
