package com.rota.facil.places.persistence.repositories;

import com.rota.facil.places.persistence.entitites.BoardPointEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BoardPointRepository extends JpaRepository<BoardPointEntity, UUID> {
    long countByPrefectureIdAndActiveTrue(UUID prefectureId);
    Optional<BoardPointEntity> findByIdAndPrefectureIdAndActiveTrue(UUID id, UUID prefectureId);
    Optional<BoardPointEntity> findByNameIgnoreCaseAndPrefectureIdAndActiveTrue(String name, UUID prefectureId);
    Page<BoardPointEntity> findAllByPrefectureIdAndActiveTrue(UUID prefectureId, Pageable pageable);

    @Query("""
        SELECT b FROM BoardPointEntity b
        WHERE b.prefectureId = :prefectureId
        AND b.id IN (:boardPointIds)
        AND b.active IS TRUE
    """)
    List<BoardPointEntity> findAllByIdAndPrefectureIdAndActive(List<UUID> boardPointIds, UUID prefectureId);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE BoardPointEntity e SET e.active = false WHERE e.prefectureId = :prefectureId")
    void deactivateAllByPrefectureId(@Param("prefectureId") UUID prefectureId);
}
