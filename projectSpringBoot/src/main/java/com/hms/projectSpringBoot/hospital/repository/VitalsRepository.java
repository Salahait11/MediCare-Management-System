package com.hms.projectSpringBoot.hospital.repository;

import com.hms.projectSpringBoot.hospital.entity.Vitals;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VitalsRepository extends JpaRepository<Vitals, Long> {

    List<Vitals> findByPatientIdOrderByRecordedAtDesc(Long patientId);

    Optional<Vitals> findFirstByPatientIdOrderByRecordedAtDesc(Long patientId);

    @Query("SELECT v FROM Vitals v WHERE v.patient.id = :patientId AND v.recordedAt >= :since ORDER BY v.recordedAt DESC")
    List<Vitals> findByPatientIdSince(@Param("patientId") Long patientId, @Param("since") java.time.LocalDateTime since);
}
