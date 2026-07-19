package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.dto.EncounterRequestDto;
import com.hms.projectSpringBoot.hospital.dto.HospitalMapper;
import com.hms.projectSpringBoot.hospital.entity.Encounter;
import com.hms.projectSpringBoot.hospital.entity.EncounterStatus;
import com.hms.projectSpringBoot.hospital.repository.AppointmentRepository;
import com.hms.projectSpringBoot.hospital.repository.EncounterRepository;
import com.hms.projectSpringBoot.security.SecurityUtils;
import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.repository.UserRepository;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EncounterService {

    @Autowired
    private EncounterRepository encounterRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private HospitalMapper hospitalMapper;

    public ApiResponse getAllEncounters() {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            String tenantId = resolveTenantId(current, null);
            List<Encounter> encounters;
            if (SecurityUtils.isDoctor(current)) {
                encounters = encounterRepository.findByDoctorIdAndTenantId(current.getId(), tenantId);
            } else if (SecurityUtils.isPatient(current)) {
                encounters = encounterRepository.findByPatientIdAndTenantId(current.getId(), tenantId);
            } else {
                encounters = encounterRepository.findAllByTenantId(tenantId);
            }
            
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Encounters fetched successfully.");
            apiResponse.setData("encounters", hospitalMapper.toEncounterResponseList(encounters));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse getEncounterById(Long id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            Encounter encounter = encounterRepository.findByIdWithRelations(id);
            if (encounter == null) {
                apiResponse.setMessage("Encounter not found.");
                return apiResponse;
            }
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Encounter fetched successfully.");
            apiResponse.setData("encounter", hospitalMapper.toEncounterResponse(encounter));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse createEncounter(EncounterRequestDto dto) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }

            Encounter encounter = hospitalMapper.toEncounterEntity(dto);
            encounter.setTenantId(resolveTenantId(current, null));

            if (dto.getPatientId() != null) {
                userRepository.findById(dto.getPatientId()).ifPresent(encounter::setPatient);
            }
            if (dto.getDoctorId() != null) {
                userRepository.findById(dto.getDoctorId()).ifPresent(encounter::setDoctor);
            }
            if (dto.getAppointmentId() != null) {
                appointmentRepository.findById(dto.getAppointmentId()).ifPresent(encounter::setAppointment);
            }

            if (encounter.getStatus() == null) {
                encounter.setStatus(EncounterStatus.PLANNED);
            }
            if (encounter.getEncounterDate() == null) {
                encounter.setEncounterDate(LocalDateTime.now());
            }

            encounterRepository.save(encounter);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Encounter created successfully.");
            apiResponse.setData("encounter", hospitalMapper.toEncounterResponse(encounter));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse updateEncounter(Long id, EncounterRequestDto dto) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            Encounter existing = encounterRepository.findById(id).orElse(null);
            if (existing == null) {
                apiResponse.setMessage("Encounter not found.");
                return apiResponse;
            }

            if (dto.getEncounterDate() != null) existing.setEncounterDate(dto.getEncounterDate());
            if (dto.getStatus() != null) existing.setStatus(dto.getStatus());
            if (dto.getType() != null) existing.setType(dto.getType());
            if (dto.getNotes() != null) existing.setNotes(dto.getNotes());
            if (dto.getDiagnosis() != null) existing.setDiagnosis(dto.getDiagnosis());

            encounterRepository.save(existing);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Encounter updated successfully.");
            apiResponse.setData("encounter", hospitalMapper.toEncounterResponse(existing));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    private String resolveTenantId(User current, String explicitTenantId) {
        if (explicitTenantId != null && !explicitTenantId.isBlank()) {
            return explicitTenantId;
        }
        if (current != null && current.getTenantId() != null && !current.getTenantId().isBlank()) {
            return current.getTenantId();
        }
        return TenantScopedEntity.DEFAULT_TENANT_ID;
    }
}
