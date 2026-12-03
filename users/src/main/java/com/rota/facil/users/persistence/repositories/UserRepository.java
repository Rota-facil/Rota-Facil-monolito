package com.rota.facil.users.persistence.repositories;

import com.rota.facil.users.http.dto.response.users.UserResponse;
import com.rota.facil.users.persistence.entities.UserEntity;
import com.rota.facil.users.domain.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID> {
    long countByPrefectureIdAndActiveTrue(UUID prefectureId);
    long countByPrefectureIdAndRoleAndActiveTrue(UUID prefectureId, Role role);
    Optional<UserEntity> findByEmailAndActiveTrue(String email);
    Optional<UserEntity> findByIdAndPrefectureId(UUID id, UUID prefectureId);

    @Query("""
        SELECT u FROM UserEntity u
        INNER JOIN u.prefecture p
        WHERE u.id = :driverId
        AND p.id = :prefectureId
        AND u.active IS TRUE
        AND u.role = com.rota.facil.users.domain.Role.DRIVER
    """)
    Optional<UserEntity> findDriverByIdAndPrefectureId(@Param(value = "driverId") UUID driverId, @Param(value = "prefectureId") UUID prefectureId);

    @Query("""
        SELECT u FROM UserEntity u
        INNER JOIN u.prefecture p
        WHERE u.id = :userId
        AND p.id = :prefectureId
        AND u.active IS TRUE
    """)
    Optional<UserEntity> findByIdAndPrefectureIdActive(@Param(value = "userId") UUID userId, @Param(value = "prefectureId") UUID prefectureId);

    @Query("""
        SELECT u FROM UserEntity u
        INNER JOIN u.prefecture p
        WHERE u.id = :userId
        AND p.id = :prefectureId
        AND u.active IS TRUE
        AND u.role = com.rota.facil.users.domain.Role.DRIVER
    """)
    Optional<UserEntity> findDriverByIdAndPrefectureIdActive(@Param(value = "userId") UUID userId, @Param(value = "prefectureId") UUID prefectureId);

    Optional<UserEntity> findFirstByNameIgnoreCaseAndPrefectureIdAndActiveTrueAndRole(
            String name,
            UUID prefectureId,
            Role role
    );

    @Query("""
        SELECT COUNT(u) FROM UserEntity u
        WHERE u.cpf = :cpf
    """)
    Integer countUsersByCpf(@Param(value = "cpf") String cpf);

    @Query("""
        SELECT COUNT(u) FROM UserEntity u
        WHERE u.email = :email
    """)
    Integer countUsersByEmail(@Param(value = "email") String email);

    @Modifying
    @Query("""
        UPDATE UserEntity u
        SET u.status = com.rota.facil.users.domain.UserStatus.AVAILABLE
        WHERE u.prefecture.id = :prefectureId
        AND u.role = com.rota.facil.users.domain.Role.DRIVER
    """)
    void prepareDriversForDeactivation(@Param("prefectureId") UUID prefectureId);

    @Modifying
    @Query("""
        UPDATE UserEntity u
        SET u.active = false
        WHERE u.prefecture.id = :prefectureId
        AND u.role IN (
            com.rota.facil.users.domain.Role.DRIVER,
            com.rota.facil.users.domain.Role.ADMIN
        )
    """)
    void deactivateDriversAndAdminsByPrefectureId(@Param("prefectureId") UUID prefectureId);

    @Modifying(clearAutomatically = true)
    @Query("""
        UPDATE UserEntity u
        SET u.prefecture = null
        WHERE u.prefecture.id = :prefectureId
        AND u.role NOT IN (
            com.rota.facil.users.domain.Role.DRIVER,
            com.rota.facil.users.domain.Role.ADMIN
        )
    """)
    void disassociateNonOperationalUsersByPrefectureId(@Param("prefectureId") UUID prefectureId);

    @Query("""
        SELECT u FROM UserEntity u
        WHERE u.cpf = :cpf
        AND u.active IS TRUE
    """)
    Optional<UserEntity> findByCpfAndActive(@Param(value = "cpf") String cpf);

    @Query("""
        SELECT u FROM UserEntity u
        WHERE u.email = :email
        AND u.active IS TRUE
    """)
    Optional<UserEntity> findByEmail(@Param(value = "email") String email);

    @Query("""
        SELECT u FROM UserEntity u
        INNER JOIN u.prefecture p
        WHERE p.id = :prefectureId
        AND u.role = com.rota.facil.users.domain.Role.DRIVER
        AND u.active IS TRUE
    """)
    List<UserEntity> findAllActiveDriversByPrefectureId(@Param(value = "prefectureId") UUID prefectureId);

    @Query("""
        SELECT u FROM UserEntity u
        INNER JOIN  u.prefecture p
        WHERE p.id = :prefectureId
        AND u.active IS TRUE
        AND u.role = com.rota.facil.users.domain.Role.STUDENT
    """)
    Page<UserEntity> findAllActiveStudentsByPrefectureId(@Param(value = "prefectureId") UUID prefectureId, @Param(value = "pageable") Pageable pageable);
}
