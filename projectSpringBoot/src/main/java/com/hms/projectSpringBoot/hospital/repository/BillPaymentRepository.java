package com.hms.projectSpringBoot.hospital.repository;

import com.hms.projectSpringBoot.hospital.entity.BillPayment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BillPaymentRepository extends JpaRepository<BillPayment, Long> {

    List<BillPayment> findByBillIdOrderByPaymentDateDesc(Long billId);

    Page<BillPayment> findByBillId(Long billId, Pageable pageable);

    @Query("SELECT SUM(p.amount) FROM BillPayment p WHERE p.bill.id = :billId AND p.paymentStatus = 'CONFIRMED'")
    Integer sumConfirmedByBillId(@Param("billId") Long billId);

    @Query("SELECT p FROM BillPayment p WHERE p.paymentDate >= :from AND p.paymentDate <= :to ORDER BY p.paymentDate DESC")
    List<BillPayment> findByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}