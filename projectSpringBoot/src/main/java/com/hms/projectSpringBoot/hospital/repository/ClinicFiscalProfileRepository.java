package com.hms.projectSpringBoot.hospital.repository;

import com.hms.projectSpringBoot.hospital.entity.ClinicFiscalProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClinicFiscalProfileRepository extends JpaRepository<ClinicFiscalProfile, Long> {
    Optional<ClinicFiscalProfile> findFirstByActiveTrueOrderByIdAsc();
}
