package com.rota.facil.files.persistence.repositories;

import com.rota.facil.files.persistence.entities.PrefectureApplicationDocumentsEntity;
import com.rota.facil.prefectures.persistence.entitites.PrefectureApplicationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PrefectureApplicationDocumentsRepository extends JpaRepository<PrefectureApplicationDocumentsEntity, UUID> {
}
