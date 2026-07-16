package com.hms.projectSpringBoot.hospital.repository;

import com.hms.projectSpringBoot.hospital.entity.Report;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {

    @EntityGraph(attributePaths = {"patient", "testEntity"})
    @Override
    Page<Report> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"patient", "testEntity"})
    @Query("SELECT r FROM Report r WHERE r.id = :id")
    Optional<Report> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"patient", "testEntity"})
    List<Report> findByTestEntityId(Long testId);

    @EntityGraph(attributePaths = {"patient", "testEntity"})
    List<Report> findByPatientId(Long patientId);

    @EntityGraph(attributePaths = {"patient", "testEntity"})
    Page<Report> findByPatientId(Long patientId, Pageable pageable);

    long countByPatientId(Long patientId);

    /** Report has no doctor/status fields — always returns 0. */
    default long countByDoctorIdAndStatus(Long doctorId, String status) {
        return 0L;
    }
}
