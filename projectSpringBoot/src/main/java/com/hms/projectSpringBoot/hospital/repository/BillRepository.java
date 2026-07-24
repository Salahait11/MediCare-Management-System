package com.hms.projectSpringBoot.hospital.repository;

import com.hms.projectSpringBoot.hospital.entity.Bill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {

    /** List plan: actors + medicines loaded eagerly. */
    @EntityGraph(attributePaths = {"patient", "doctor", "pharmacist", "medicineList", "medicineList.manufacturer"})
    @Override
    Page<Bill> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"patient", "doctor", "pharmacist", "medicineList", "medicineList.manufacturer"})
    @Query("SELECT b FROM Bill b WHERE b.id = :id")
    Optional<Bill> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"patient", "doctor", "pharmacist"})
    List<Bill> findByPatientId(Long patientId);

    @EntityGraph(attributePaths = {"patient", "doctor", "pharmacist"})
    List<Bill> findByDoctorId(Long doctorId);

    @EntityGraph(attributePaths = {"patient", "doctor", "pharmacist"})
    List<Bill> findByPharmacistId(Long pharmacistId);

    @EntityGraph(attributePaths = {"patient", "doctor", "pharmacist"})
    Page<Bill> findByPatientId(Long patientId, Pageable pageable);

    @EntityGraph(attributePaths = {"patient", "doctor", "pharmacist"})
    Page<Bill> findByDoctorId(Long doctorId, Pageable pageable);

    @EntityGraph(attributePaths = {"patient", "doctor", "pharmacist"})
    Page<Bill> findByPharmacistId(Long pharmacistId, Pageable pageable);

    long countByPatientId(Long patientId);
    long countByDoctorId(Long doctorId);
    long countByPharmacistId(Long pharmacistId);
    boolean existsByDescription(String description);

    /** Find the auto-generated consultation invoice for a given encounter. */
    @EntityGraph(attributePaths = {"patient", "doctor"})
    java.util.Optional<Bill> findByEncounterId(Long encounterId);

    boolean existsByEncounterId(Long encounterId);


    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Bill b")
    long sumTotalAmount();

    @Query("SELECT COALESCE(SUM(b.amountPaid), 0) FROM Bill b")
    long sumAmountPaid();

        @Query("SELECT COUNT(b) FROM Bill b WHERE b.status IS NULL OR b.status <> com.hms.projectSpringBoot.hospital.entity.BillStatus.PAID")
    long countPendingBills();

    @Query(value = """
            SELECT DATE_FORMAT(COALESCE(b.invoice_date, DATE(b.created_at)), '%Y-%m') AS ym,
                   COALESCE(SUM(b.total_amount), 0)
            FROM bills b
            WHERE COALESCE(b.invoice_date, DATE(b.created_at)) >= :fromDate
            GROUP BY ym
            ORDER BY ym
            """, nativeQuery = true)
    List<Object[]> sumTotalByMonthSince(@Param("fromDate") LocalDate fromDate);

    @Query(value = """
            SELECT DATE_FORMAT(COALESCE(b.invoice_date, DATE(b.created_at)), '%Y-%m') AS ym,
                   COALESCE(SUM(b.total_amount), 0)
            FROM bills b
            WHERE b.patient_id = :patientId
              AND COALESCE(b.invoice_date, DATE(b.created_at)) >= :fromDate
            GROUP BY ym
            ORDER BY ym
            """, nativeQuery = true)
    List<Object[]> sumTotalByPatientAndMonthSince(
            @Param("patientId") Long patientId,
            @Param("fromDate") LocalDate fromDate);

    @Query(value = """
            SELECT DATE_FORMAT(COALESCE(b.invoice_date, DATE(b.created_at)), '%Y-%m') AS ym,
                   COALESCE(SUM(b.total_amount), 0)
            FROM bills b
            WHERE b.pharmacist_id = :pharmacistId
              AND COALESCE(b.invoice_date, DATE(b.created_at)) >= :fromDate
            GROUP BY ym
            ORDER BY ym
            """, nativeQuery = true)
    List<Object[]> sumTotalByPharmacistAndMonthSince(
            @Param("pharmacistId") Long pharmacistId,
            @Param("fromDate") LocalDate fromDate);

    long countByStatus(com.hms.projectSpringBoot.hospital.entity.BillStatus status);

    long countByPharmacistIdAndStatus(Long pharmacistId, com.hms.projectSpringBoot.hospital.entity.BillStatus status);
}
