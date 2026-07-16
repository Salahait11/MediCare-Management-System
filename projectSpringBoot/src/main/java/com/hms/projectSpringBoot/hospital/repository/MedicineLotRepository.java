package com.hms.projectSpringBoot.hospital.repository;

import com.hms.projectSpringBoot.hospital.entity.MedicineLot;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MedicineLotRepository extends JpaRepository<MedicineLot, Long> {

    Page<MedicineLot> findByMedicineId(Long medicineId, Pageable pageable);

    List<MedicineLot> findByMedicineIdOrderByExpiryDateAsc(Long medicineId);

    @Query("SELECT l FROM MedicineLot l WHERE l.medicine.id = :medicineId AND l.quantityRemaining > 0 ORDER BY l.expiryDate ASC")
    List<MedicineLot> findAvailableLotsForMedicine(@Param("medicineId") Long medicineId);

    @Query("SELECT l FROM MedicineLot l WHERE l.expiryDate <= :date AND l.quantityRemaining > 0")
    List<MedicineLot> findExpiringLots(@Param("date") LocalDate date);

    @Query("SELECT l FROM MedicineLot l WHERE l.expiryDate <= :date AND l.quantityRemaining > 0")
    List<MedicineLot> findExpiredLots(@Param("date") LocalDate date);

    long countByMedicineIdAndQuantityRemainingGreaterThan(Long medicineId, int threshold);

    @Query("SELECT SUM(l.quantityRemaining) FROM MedicineLot l WHERE l.medicine.id = :medicineId")
    Integer sumQuantityRemainingByMedicineId(@Param("medicineId") Long medicineId);
}