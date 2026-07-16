package com.hms.projectSpringBoot.security.repository;

import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.User;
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
public interface UserRepository extends JpaRepository<User, Long> {

    String PROFILE_GRAPH = "department,doctorProfile,nurseProfile,patientProfile";

    @EntityGraph(attributePaths = {"department", "doctorProfile", "nurseProfile", "patientProfile"})
    Optional<User> findByEmail(String email);

    @EntityGraph(attributePaths = {"department", "doctorProfile", "nurseProfile", "patientProfile"})
    @Query("SELECT u FROM User u WHERE u.id = :id")
    Optional<User> findDetailedById(@Param("id") Long id);

    Optional<List<User>> findAllByRole(Role role);

    @EntityGraph(attributePaths = {"department", "doctorProfile", "nurseProfile", "patientProfile"})
    Page<User> findAllByRole(Role role, Pageable pageable);

    @EntityGraph(attributePaths = {"department", "doctorProfile", "nurseProfile", "patientProfile"})
    @Override
    Page<User> findAll(Pageable pageable);

    long countByRole(Role role);

    List<User> findByDepartmentIdAndRole(Long departmentId, Role role);

    /** Avoid loading users collection on Department when checking delete safety. */
    long countByDepartment_Id(Integer departmentId);

    /** Staff (non-patient, non-admin) headcount per department name. */
    @Query(value = """
            SELECT COALESCE(d.department_name, '—') AS dept, COUNT(u.id) AS cnt
            FROM departments d
            LEFT JOIN users u ON u.department_id = d.id
                 AND u.role NOT IN ('PATIENT', 'ADMIN')
            GROUP BY d.id, d.department_name
            ORDER BY d.department_name
            """, nativeQuery = true)
    List<Object[]> countStaffByDepartment();
}
