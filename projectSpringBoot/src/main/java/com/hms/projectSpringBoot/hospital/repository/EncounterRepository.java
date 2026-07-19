package com.hms.projectSpringBoot.hospital.repository;

import com.hms.projectSpringBoot.hospital.entity.Encounter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EncounterRepository extends JpaRepository<Encounter, Long> {

    @Query("SELECT e FROM Encounter e JOIN FETCH e.patient JOIN FETCH e.doctor WHERE e.tenantId = :tenantId")
    List<Encounter> findAllByTenantId(@Param("tenantId") String tenantId);

    @Query("SELECT e FROM Encounter e JOIN FETCH e.patient JOIN FETCH e.doctor WHERE e.patient.id = :patientId AND e.tenantId = :tenantId")
    List<Encounter> findByPatientIdAndTenantId(@Param("patientId") Long patientId, @Param("tenantId") String tenantId);

    @Query("SELECT e FROM Encounter e JOIN FETCH e.patient JOIN FETCH e.doctor WHERE e.doctor.id = :doctorId AND e.tenantId = :tenantId")
    List<Encounter> findByDoctorIdAndTenantId(@Param("doctorId") Long doctorId, @Param("tenantId") String tenantId);

    @Query("SELECT e FROM Encounter e LEFT JOIN FETCH e.patient LEFT JOIN FETCH e.doctor LEFT JOIN FETCH e.appointment WHERE e.id = :id")
    Encounter findByIdWithRelations(@Param("id") Long id);
}
