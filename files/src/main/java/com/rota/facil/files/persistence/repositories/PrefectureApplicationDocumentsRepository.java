package com.rota.facil.files.persistence.repositories;

import com.rota.facil.files.http.dto.response.FileResponse;
import com.rota.facil.files.persistence.entities.PrefectureApplicationDocumentsEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureApplicationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PrefectureApplicationDocumentsRepository extends JpaRepository<PrefectureApplicationDocumentsEntity, UUID> {
    @Query("""
        SELECT pad_ FROM PrefectureApplicationDocumentsEntity pad_
        INNER JOIN pad_.prefectureApplication pa
        WHERE pa.id = :applicationId
    """)
    List<PrefectureApplicationDocumentsEntity> findAllByPrefectureApplicationId(@Param(value = "applicationId") UUID applicationId);
}
