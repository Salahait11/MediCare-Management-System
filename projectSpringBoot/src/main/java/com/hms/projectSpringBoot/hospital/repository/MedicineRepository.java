package com.hms.projectSpringBoot.hospital.repository;

import com.hms.projectSpringBoot.hospital.entity.Medicine;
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
public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    @EntityGraph(attributePaths = {"manufacturer"})
    @Override
    Page<Medicine> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"manufacturer"})
    @Query("SELECT m FROM Medicine m WHERE m.id = :id")
    Optional<Medicine> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"manufacturer"})
    List<Medicine> findByMedicineNameContainingIgnoreCase(String medicineName);

    @EntityGraph(attributePaths = {"manufacturer"})
    List<Medicine> findByManufacturer_Id(Long manufacturerId);

    List<Medicine> findByStockGreaterThanEqual(int stock);

    long countByStockLessThanEqual(int stock);

    long countByStockGreaterThan(int stock);

    @Query("SELECT COALESCE(SUM(m.stock), 0) FROM Medicine m")
    long sumStockUnits();
}
