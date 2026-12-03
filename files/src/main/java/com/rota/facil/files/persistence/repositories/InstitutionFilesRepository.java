package com.rota.facil.files.persistence.repositories;

import com.rota.facil.files.domain.enums.FileCategory;
import com.rota.facil.files.persistence.entities.InstitutionFilesEntity;
import com.rota.facil.places.persistence.entitites.InstitutionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InstitutionFilesRepository extends JpaRepository<InstitutionFilesEntity, UUID> {
    @Query("""
        SELECT if FROM InstitutionFilesEntity if
        INNER JOIN if.institution i
        INNER JOIN if.file.prefecture p
        WHERE if.id = :fileId
        AND i.id = :institutionId
        AND p.id = :prefectureId
        AND if.file.fileCategory = :fileCategory
    """)
    Optional<InstitutionFilesEntity> findByIdAndInstitutionIdAndPrefectureAndFileCategory(@Param(value = "fileId") UUID fileId, @Param(value = "institutionId") UUID institutionId, @Param(value = "prefectureId") UUID prefectureId, @Param(value = "fileCategory") FileCategory fileCategory);

    @Query("""
        SELECT if FROM InstitutionFilesEntity if
        INNER JOIN if.institution i
        INNER JOIN if.file f
        INNER JOIN f.prefecture p
        WHERE i.id = :institutionId
        AND p.id = :prefectureId
        AND if.file.fileCategory = :fileCategory
        ORDER BY f.createdAt DESC
    """)
    List<InstitutionFilesEntity> findAllByInstitutionIdAndPrefectureIdAndFileCategory(@Param(value = "institutionId") UUID institutionId, @Param(value = "prefectureId") UUID prefectureId, @Param(value = "fileCategory") FileCategory fileCategory);

    @Query("""
        SELECT if FROM InstitutionFilesEntity if
        INNER JOIN if.institution i
        INNER JOIN if.file f
        INNER JOIN f.prefecture p
        WHERE i.id = :institutionId
        AND p.id = :prefectureId
        AND if.file.fileCategory = :fileCategory
        ORDER BY f.createdAt DESC
    """)
    Optional<InstitutionFilesEntity> findByInstitutionIdAndPrefectureIdAndFileCategory(@Param(value = "institutionId") UUID institutionId, @Param(value = "prefectureId") UUID prefectureId, @Param(value = "fileCategory") FileCategory fileCategory);

    @Query("""
        SELECT if FROM InstitutionFilesEntity if
        INNER JOIN if.institution i
        INNER JOIN if.file f
        INNER JOIN f.prefecture p
        WHERE i.id = :institutionId
        AND p.id = :prefectureId
    """)
    Optional<InstitutionFilesEntity> findPhotoByInstitutionIdAndPrefectureId(@Param(value = "institutionId") UUID institutionId, @Param(value = "prefectureId") UUID prefectureId);
}
