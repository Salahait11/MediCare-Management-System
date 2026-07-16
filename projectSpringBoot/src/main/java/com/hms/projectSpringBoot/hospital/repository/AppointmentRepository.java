package com.hms.projectSpringBoot.hospital.repository;

import com.hms.projectSpringBoot.hospital.entity.Appointment;
import com.hms.projectSpringBoot.hospital.entity.AppointmentStatus;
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
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @EntityGraph(attributePaths = {"doctor", "requestedBy"})
    @Query("SELECT a FROM Appointment a WHERE a.id = :id")
    Optional<Appointment> findDetailedById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"doctor", "requestedBy"})
    @Override
    Page<Appointment> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"doctor", "requestedBy"})
    List<Appointment> findByRequestedById(Long userId);

    @EntityGraph(attributePaths = {"doctor", "requestedBy"})
    List<Appointment> findByDoctorId(Long doctorId);

    @EntityGraph(attributePaths = {"doctor", "requestedBy"})
    List<Appointment> findByNameContaining(String name);

    List<Appointment> findByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = {"doctor", "requestedBy"})
    Page<Appointment> findByDoctorId(Long doctorId, Pageable pageable);

    @EntityGraph(attributePaths = {"doctor", "requestedBy"})
    Page<Appointment> findByRequestedById(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"doctor", "requestedBy"})
    @Query("""
            SELECT a FROM Appointment a
            WHERE a.requestedBy.id = :userId
               OR LOWER(a.email) = LOWER(:email)
            """)
    Page<Appointment> findAccessibleForPatient(
            @Param("userId") Long userId,
            @Param("email") String email,
            Pageable pageable);

    long countByDoctorId(Long doctorId);

    long countByRequestedById(Long userId);

    @Query(value = """
            SELECT a FROM Appointment a
            WHERE a.date = :date
            AND a.status = :status
            """)
    List<Appointment> findByDateAndStatus(
            @Param("date") java.sql.Date date,
            @Param("status") AppointmentStatus status);

    @EntityGraph(attributePaths = {"doctor", "requestedBy"})
    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND a.status IN :statuses")
    List<Appointment> findByDoctorIdAndStatusIn(
            @Param("doctorId") Long doctorId,
            @Param("statuses") List<AppointmentStatus> statuses);

    @Query(value = """
            SELECT DATE_FORMAT(a.date, '%Y-%m') AS ym, COUNT(*) AS cnt
            FROM appointments a
            WHERE a.date >= :fromDate
            GROUP BY ym
            ORDER BY ym
            """, nativeQuery = true)
    List<Object[]> countByMonthSince(@Param("fromDate") java.time.LocalDate fromDate);

    @Query(value = """
            SELECT DATE_FORMAT(a.date, '%Y-%m') AS ym, COUNT(*) AS cnt
            FROM appointments a
            WHERE a.doctor_id = :doctorId AND a.date >= :fromDate
            GROUP BY ym
            ORDER BY ym
            """, nativeQuery = true)
    List<Object[]> countByDoctorAndMonthSince(
            @Param("doctorId") Long doctorId,
            @Param("fromDate") java.time.LocalDate fromDate);

    @Query(value = """
            SELECT DATE_FORMAT(a.date, '%Y-%m') AS ym, COUNT(*) AS cnt
            FROM appointments a
            WHERE a.user_id = :userId AND a.date >= :fromDate
            GROUP BY ym
            ORDER BY ym
            """, nativeQuery = true)
    List<Object[]> countByPatientAndMonthSince(
            @Param("userId") Long userId,
            @Param("fromDate") java.time.LocalDate fromDate);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.date = :date AND a.status = :status")
    long countByDateAndStatus(
            @Param("date") java.sql.Date date,
            @Param("status") AppointmentStatus status);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.date = :date AND a.status IN :statuses")
    long countByDateAndStatusIn(
            @Param("date") java.sql.Date date,
            @Param("statuses") List<AppointmentStatus> statuses);

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.requestedBy.id = :userId AND a.date > :date")
    long countByRequestedByIdAndDateAfter(
            @Param("userId") Long userId,
            @Param("date") java.sql.Date date);
}
