package com.rota.facil.audit.persistence.repositories;

import com.rota.facil.audit.persistence.entities.AuditEventEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditEventRepository extends JpaRepository<AuditEventEntity, UUID> {
    Page<AuditEventEntity> findAllByPrefectureIdOrderByOccurredAtDesc(UUID prefectureId, Pageable pageable);

    Page<AuditEventEntity> findAllByOrderByOccurredAtDesc(Pageable pageable);
}
