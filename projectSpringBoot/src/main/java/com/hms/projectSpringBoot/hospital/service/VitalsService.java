package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.entity.Vitals;
import com.hms.projectSpringBoot.hospital.repository.VitalsRepository;
import com.hms.projectSpringBoot.security.SecurityUtils;
import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class VitalsService {

    @Autowired
    private VitalsRepository vitalsRepository;

    private String resolveTenantId(User current, String explicitTenantId) {
        if (explicitTenantId != null && !explicitTenantId.isBlank()) {
            return explicitTenantId;
        }
        if (current != null && current.getTenantId() != null && !current.getTenantId().isBlank()) {
            return current.getTenantId();
        }
        return TenantScopedEntity.DEFAULT_TENANT_ID;
    }

    @Transactional
    public ApiResponse saveVitals(Vitals vitals) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            if (vitals.getPatient() == null || vitals.getPatient().getId() == null) {
                apiResponse.setMessage("Patient is required.");
                return apiResponse;
            }
            vitals.setRecordedBy(current);
            vitals.setTenantId(resolveTenantId(current, vitals.getTenantId()));
            Vitals saved = vitalsRepository.save(vitals);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Vitals recorded successfully.");
            apiResponse.setData("vitals", saved);
        } catch (Exception e) {
            apiResponse.setMessage("Error saving vitals: " + e.getMessage());
        }
        return apiResponse;
    }

    public ApiResponse getVitalsByPatientId(Long patientId) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            List<Vitals> vitalsList = vitalsRepository.findByPatientIdOrderByRecordedAtDesc(patientId);
            apiResponse.setSuccessful(true);
            apiResponse.setData("vitals", vitalsList);
            apiResponse.setData("totalElements", vitalsList.size());
        } catch (Exception e) {
            apiResponse.setMessage("Error fetching vitals: " + e.getMessage());
        }
        return apiResponse;
    }

    public ApiResponse getLatestVitals(Long patientId) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            return vitalsRepository.findFirstByPatientIdOrderByRecordedAtDesc(patientId)
                    .map(vitals -> {
                        apiResponse.setSuccessful(true);
                        apiResponse.setData("vitals", vitals);
                        return apiResponse;
                    })
                    .orElseGet(() -> {
                        apiResponse.setSuccessful(true);
                        apiResponse.setData("vitals", null);
                        apiResponse.setMessage("No previous vitals found.");
                        return apiResponse;
                    });
        } catch (Exception e) {
            apiResponse.setMessage("Error fetching latest vitals: " + e.getMessage());
        }
        return apiResponse;
    }
}
