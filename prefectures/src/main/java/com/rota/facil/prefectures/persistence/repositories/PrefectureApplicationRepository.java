package com.rota.facil.prefectures.persistence.repositories;

import com.rota.facil.prefectures.persistence.entitites.PrefectureApplicationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PrefectureApplicationRepository extends JpaRepository<PrefectureApplicationEntity, UUID> {
    @Query("""
        SELECT pa FROM PrefectureApplicationEntity pa
        WHERE pa.publicAccessToken = :publicAccessToken
    """)
    Optional<PrefectureApplicationEntity> findByPublicAccessToken(@Param(value = "publicAccessToken") UUID publicAccessToken);
}
