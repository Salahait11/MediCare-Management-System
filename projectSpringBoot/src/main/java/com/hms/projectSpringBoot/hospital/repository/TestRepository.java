package com.hms.projectSpringBoot.hospital.repository;

import com.hms.projectSpringBoot.hospital.entity.LabPriority;
import com.hms.projectSpringBoot.hospital.entity.LabStatus;
import com.hms.projectSpringBoot.hospital.entity.TestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestRepository extends JpaRepository<TestEntity, Long> {

    @Query("SELECT COUNT(t) FROM TestEntity t WHERE t.status = :status")
    long countByStatus(@Param("status") LabStatus status);

    @Query("SELECT COUNT(t) FROM TestEntity t WHERE t.priority = :priority")
    long countByPriority(@Param("priority") LabPriority priority);
}
