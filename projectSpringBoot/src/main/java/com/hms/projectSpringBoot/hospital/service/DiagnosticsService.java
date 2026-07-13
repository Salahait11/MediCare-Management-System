package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.entity.Diagnostics;
import com.hms.projectSpringBoot.hospital.repository.DiagnosticsRepository;
import com.hms.projectSpringBoot.security.SecurityUtils;
import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class DiagnosticsService {

    @Autowired
    private DiagnosticsRepository diagnosticsRepository;

    public ApiResponse getAllDiagnostics() {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            List<Diagnostics> diagnosticsList;
            if (SecurityUtils.isPatient(current) && current.getId() != null) {
                diagnosticsList = diagnosticsRepository.findByPatientId(current.getId());
            } else if (SecurityUtils.isDoctor(current)
                    && !SecurityUtils.isAdmin(current)
                    && !SecurityUtils.isLab(current)) {
                diagnosticsList = diagnosticsRepository.findByDoctorId(current.getId());
            } else if (SecurityUtils.isAdmin(current)
                    || SecurityUtils.isLab(current)
                    || SecurityUtils.isRole(current, com.hms.projectSpringBoot.security.entity.Role.NURSE)) {
                diagnosticsList = diagnosticsRepository.findAll();
            } else {
                diagnosticsList = Collections.emptyList();
            }
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Diagnostics fetched successfully.");
            apiResponse.setData("diagnostics", diagnosticsList);
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse getDiagnosticsById(Long id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            Optional<Diagnostics> diagnostics = diagnosticsRepository.findDetailedById(id);
            if (diagnostics.isEmpty()) {
                apiResponse.setMessage("Diagnostics not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessDiagnostics(SecurityUtils.currentUser(), diagnostics.get())) {
                apiResponse.setMessage("Access denied for this diagnostics record.");
                return apiResponse;
            }
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Diagnostics fetched successfully.");
            apiResponse.setData("diagnostics", diagnostics.get());
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse createDiagnostics(Diagnostics diagnostics) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (SecurityUtils.isPatient(current)) {
                apiResponse.setMessage("Access denied: patients cannot create diagnostics.");
                return apiResponse;
            }
            if (SecurityUtils.isDoctor(current) && !SecurityUtils.isAdmin(current)) {
                diagnostics.setDoctor(current);
            }
            diagnostics.setTenantId(resolveTenantId(current, diagnostics.getTenantId()));
            diagnostics.setCreatedAt(LocalDateTime.now());
            diagnostics.setUpdatedAt(LocalDateTime.now());
            Diagnostics savedDiagnostics = diagnosticsRepository.save(diagnostics);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Diagnostics created successfully.");
            apiResponse.setData("diagnostics", savedDiagnostics);
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse updateDiagnostics(Long id, Diagnostics updatedDiagnostics) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            return diagnosticsRepository.findDetailedById(id).map(diagnostics -> {
                if (!SecurityUtils.canAccessDiagnostics(current, diagnostics)
                        || SecurityUtils.isPatient(current)) {
                    apiResponse.setMessage("Access denied for this diagnostics record.");
                    return apiResponse;
                }
                diagnostics.setTestDate(updatedDiagnostics.getTestDate());
                diagnostics.setTestResult(updatedDiagnostics.getTestResult());
                diagnostics.setPrice(updatedDiagnostics.getPrice());
                diagnostics.setUpdatedAt(LocalDateTime.now());
                diagnostics.setDoctor(updatedDiagnostics.getDoctor());
                diagnostics.setPatient(updatedDiagnostics.getPatient());
                diagnostics.setTenantId(diagnostics.getTenantId());
                Diagnostics savedDiagnostics = diagnosticsRepository.save(diagnostics);

                apiResponse.setSuccessful(true);
                apiResponse.setMessage("Diagnostics updated successfully.");
                apiResponse.setData("diagnostics", savedDiagnostics);
                return apiResponse;
            }).orElseGet(() -> {
                apiResponse.setMessage("Diagnostics not found.");
                return apiResponse;
            });
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse deleteDiagnostics(Long id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            Optional<Diagnostics> opt = diagnosticsRepository.findDetailedById(id);
            if (opt.isEmpty()) {
                apiResponse.setMessage("Diagnostics not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessDiagnostics(current, opt.get()) || SecurityUtils.isPatient(current)) {
                apiResponse.setMessage("Access denied for this diagnostics record.");
                return apiResponse;
            }
            diagnosticsRepository.deleteById(id);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Diagnostics deleted successfully.");
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public List<Diagnostics> getDiagnosticsByPatientId(Long patientId) {
        User current = SecurityUtils.currentUser();
        if (SecurityUtils.isPatient(current) && (patientId == null || !patientId.equals(current.getId()))) {
            return Collections.emptyList();
        }
        return diagnosticsRepository.findByPatientId(patientId).stream()
                .filter(d -> SecurityUtils.canAccessDiagnostics(current, d))
                .toList();
    }

    public List<Diagnostics> getDiagnosticsByDoctorId(Long doctorId) {
        User current = SecurityUtils.currentUser();
        if (SecurityUtils.isDoctor(current)
                && !SecurityUtils.isAdmin(current)
                && (doctorId == null || !doctorId.equals(current.getId()))) {
            return Collections.emptyList();
        }
        return diagnosticsRepository.findByDoctorId(doctorId).stream()
                .filter(d -> SecurityUtils.canAccessDiagnostics(current, d))
                .toList();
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
