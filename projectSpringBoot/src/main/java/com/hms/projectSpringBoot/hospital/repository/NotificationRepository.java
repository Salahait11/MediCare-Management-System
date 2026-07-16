package com.hms.projectSpringBoot.hospital.repository;

import com.hms.projectSpringBoot.hospital.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByTenantIdAndUserIdOrderByCreatedAtDesc(String tenantId, Long userId, Pageable pageable);

    Page<Notification> findByTenantIdAndTargetRoleOrderByCreatedAtDesc(String tenantId, String targetRole, Pageable pageable);

    @Query("SELECT n FROM Notification n WHERE n.tenantId = :tenantId AND (n.userId = :userId OR n.targetRole = :role) ORDER BY n.createdAt DESC")
    Page<Notification> findForUser(@Param("tenantId") String tenantId, @Param("userId") Long userId, @Param("role") String role, Pageable pageable);

    long countByTenantIdAndUserIdAndIsReadFalse(String tenantId, Long userId);

    long countByTenantIdAndTargetRoleAndIsReadFalse(String tenantId, String targetRole);

    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :now WHERE n.id IN :ids")
    int markAsRead(@Param("ids") List<Long> ids, @Param("now") LocalDateTime now);

    @Query("SELECT n FROM Notification n WHERE n.tenantId = :tenantId AND n.type = :type AND n.createdAt >= :from ORDER BY n.createdAt DESC")
    List<Notification> findRecentByType(@Param("tenantId") String tenantId, @Param("type") String type, @Param("from") LocalDateTime from);
}