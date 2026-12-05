package com.rota.facil.files.persistence.repositories;

import com.rota.facil.files.persistence.entities.RouteFilesEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;
import java.util.List;

public interface RouteFilesRepository extends JpaRepository<RouteFilesEntity, UUID> {
    @Query("""
        SELECT routeFile FROM RouteFilesEntity routeFile
        JOIN FETCH routeFile.file file
        WHERE routeFile.route.id = :routeId
        ORDER BY file.createdAt DESC
    """)
    List<RouteFilesEntity> findAllByRouteIdOrderByFileCreatedAtDesc(@Param("routeId") UUID routeId);
}

