package com.hms.projectSpringBoot.hospital.repository;

import com.hms.projectSpringBoot.hospital.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    @Query("SELECT a FROM HospitalAuditLog a WHERE a.entityType = :entityType AND a.entityId = :entityId ORDER BY a.createdAt DESC")
    List<AuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
            @Param("entityType") String entityType,
            @Param("entityId") Long entityId);

    @Query("SELECT a FROM HospitalAuditLog a WHERE a.userId = :userId ORDER BY a.createdAt DESC")
    Page<AuditLog> findByUserIdOrderByCreatedAtDesc(
            @Param("userId") Long userId,
            Pageable pageable);

    @Query("SELECT a FROM HospitalAuditLog a WHERE a.createdAt >= :from AND a.createdAt <= :to ORDER BY a.createdAt DESC")
    Page<AuditLog> findByDateRange(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            Pageable pageable);

    @Query("SELECT a FROM HospitalAuditLog a WHERE a.entityType = :entityType AND a.action = :action ORDER BY a.createdAt DESC")
    List<AuditLog> findByEntityTypeAndAction(
            @Param("entityType") String entityType,
            @Param("action") String action);

    long countByEntityTypeAndCreatedAtBetween(
            String entityType,
            LocalDateTime from,
            LocalDateTime to);
}