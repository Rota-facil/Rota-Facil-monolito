package com.rota.facil.files.persistence.repositories;

import com.rota.facil.files.persistence.entities.RouteFilesEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RouteFilesRepository extends JpaRepository<RouteFilesEntity, UUID> {
}

