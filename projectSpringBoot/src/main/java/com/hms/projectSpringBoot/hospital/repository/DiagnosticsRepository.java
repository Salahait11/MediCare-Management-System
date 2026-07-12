package com.hms.projectSpringBoot.hospital.repository;

import com.hms.projectSpringBoot.hospital.entity.Diagnostics;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiagnosticsRepository extends JpaRepository<Diagnostics, Long> {

    @EntityGraph(attributePaths = {"doctor", "patient"})
    @Override
    List<Diagnostics> findAll();

    @EntityGraph(attributePaths = {"doctor", "patient"})
    List<Diagnostics> findByPatientId(Long patientId);

    @EntityGraph(attributePaths = {"doctor", "patient"})
    List<Diagnostics> findByDoctorId(Long doctorId);

    @EntityGraph(attributePaths = {"doctor", "patient"})
    @Query("SELECT d FROM Diagnostics d WHERE d.id = :id")
    Optional<Diagnostics> findDetailedById(@Param("id") Long id);
}
