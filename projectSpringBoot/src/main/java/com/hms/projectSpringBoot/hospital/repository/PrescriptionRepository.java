package com.hms.projectSpringBoot.hospital.repository;

import com.hms.projectSpringBoot.hospital.entity.Prescription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    @EntityGraph(attributePaths = {"doctor", "patient"})
    @Override
    Page<Prescription> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"doctor", "patient", "TestEntityList"})
    @Query("SELECT p FROM Prescription p WHERE p.id = :id")
    Optional<Prescription> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"doctor", "patient"})
    List<Prescription> findByDoctor_Id(Long doctorId);

    @EntityGraph(attributePaths = {"doctor", "patient"})
    List<Prescription> findByPatient_Id(Long patientId);

    @EntityGraph(attributePaths = {"doctor", "patient"})
    List<Prescription> findByPrescriptionDate(Date prescriptionDate);

    @EntityGraph(attributePaths = {"doctor", "patient"})
    Page<Prescription> findByDoctor_Id(Long doctorId, Pageable pageable);

    @EntityGraph(attributePaths = {"doctor", "patient"})
    Page<Prescription> findByPatient_Id(Long patientId, Pageable pageable);

    long countByDoctor_Id(Long doctorId);

    long countByPatient_Id(Long patientId);

    @Query(value = """
            SELECT DATE_FORMAT(p.prescription_date, '%Y-%m') AS ym, COUNT(*) AS cnt
            FROM prescriptions p
            WHERE p.prescription_date >= :fromDate
            GROUP BY ym
            ORDER BY ym
            """, nativeQuery = true)
    List<Object[]> countByMonthSince(@Param("fromDate") java.time.LocalDate fromDate);

    @Query(value = """
            SELECT DATE_FORMAT(p.prescription_date, '%Y-%m') AS ym, COUNT(*) AS cnt
            FROM prescriptions p
            WHERE p.doctor_id = :doctorId AND p.prescription_date >= :fromDate
            GROUP BY ym
            ORDER BY ym
            """, nativeQuery = true)
    List<Object[]> countByDoctorAndMonthSince(
            @Param("doctorId") Long doctorId,
            @Param("fromDate") java.time.LocalDate fromDate);

    @Query(value = """
            SELECT DATE_FORMAT(p.prescription_date, '%Y-%m') AS ym, COUNT(*) AS cnt
            FROM prescriptions p
            WHERE p.patient_id = :patientId AND p.prescription_date >= :fromDate
            GROUP BY ym
            ORDER BY ym
            """, nativeQuery = true)
    List<Object[]> countByPatientAndMonthSince(
            @Param("patientId") Long patientId,
            @Param("fromDate") java.time.LocalDate fromDate);

    @Query("SELECT COUNT(p) FROM Prescription p WHERE p.doctor.id = :doctorId AND p.status = :status")
    long countByDoctorIdAndStatus(@Param("doctorId") Long doctorId, @Param("status") String status);

    default long countByPatientId(Long patientId) {
        return countByPatient_Id(patientId);
    }
}
