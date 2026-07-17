package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.dto.HospitalMapper;
import com.hms.projectSpringBoot.hospital.entity.Report;
import com.hms.projectSpringBoot.hospital.repository.ReportRepository;
import com.hms.projectSpringBoot.security.SecurityUtils;
import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.util.ApiResponse;
import com.hms.projectSpringBoot.util.PageResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ReportService {

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private HospitalMapper hospitalMapper;

    public ApiResponse getAllReports() {
        return getAllReports(0, PageResponses.DEFAULT_SIZE);
    }

    public ApiResponse getAllReports(Integer page, Integer size) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            Pageable pageable = PageResponses.of(page, size, "id", "desc");
            Page<Report> reports;
            if (SecurityUtils.isPatient(current) && current.getId() != null) {
                reports = reportRepository.findByPatientId(current.getId(), pageable);
            } else if (SecurityUtils.isLab(current)
                    || SecurityUtils.isDoctor(current)
                    || SecurityUtils.isAdmin(current)
                    || SecurityUtils.isRole(current, com.hms.projectSpringBoot.security.entity.Role.NURSE)) {
                reports = reportRepository.findAll(pageable);
            } else {
                reports = Page.empty(pageable);
            }
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Reports fetched successfully.");
            PageResponses.putPageMapped(apiResponse, "reports", reports, hospitalMapper::toReportResponse);
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse getReportById(Long id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            Optional<Report> report = reportRepository.findDetailedById(id);
            if (report.isEmpty()) {
                apiResponse.setMessage("Report not found.");
                return apiResponse;
            }
            Report r = report.get();
            if (!SecurityUtils.canAccessReport(SecurityUtils.currentUser(), r)) {
                apiResponse.setMessage("Access denied for this report.");
                return apiResponse;
            }
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Report fetched successfully.");
            apiResponse.setData("report", hospitalMapper.toReportResponse(r));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    @Transactional
    public ApiResponse createReport(Report report) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (SecurityUtils.isPatient(current)) {
                apiResponse.setMessage("Access denied: patients cannot create reports.");
                return apiResponse;
            }
            report.setTenantId(resolveTenantId(current, report.getTenantId()));
            report.setCreatedAt(LocalDateTime.now());
            report.setUpdatedAt(LocalDateTime.now());
            Report createdReport = reportRepository.save(report);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Report created successfully.");
            apiResponse.setData("report", hospitalMapper.toReportResponse(createdReport));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    @Transactional
    public ApiResponse updateReportStatus(Long id, String newStatus) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            Optional<Report> report = reportRepository.findDetailedById(id);
            if (report.isEmpty()) {
                apiResponse.setMessage("Report not found.");
                return apiResponse;
            }
            Report existing = report.get();
            if (!SecurityUtils.canAccessReport(current, existing) || SecurityUtils.isPatient(current)) {
                apiResponse.setMessage("Access denied for this report.");
                return apiResponse;
            }
            existing.setStatus(newStatus);
            existing.setUpdatedAt(LocalDateTime.now());
            reportRepository.save(existing);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Report status updated to " + newStatus + ".");
            apiResponse.setData("report", hospitalMapper.toReportResponse(existing));
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
        }
        return apiResponse;
    }

    @Transactional
    public ApiResponse updateReport(Long id, Report updatedReport) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            Optional<Report> report = reportRepository.findDetailedById(id);
            if (report.isEmpty()) {
                apiResponse.setMessage("Report not found.");
                return apiResponse;
            }
            Report existingReport = report.get();
            if (!SecurityUtils.canAccessReport(current, existingReport) || SecurityUtils.isPatient(current)) {
                apiResponse.setMessage("Access denied for this report.");
                return apiResponse;
            }
            existingReport.setReportName(updatedReport.getReportName());
            existingReport.setDescription(updatedReport.getDescription());
            existingReport.setSampleId(updatedReport.getSampleId());
            existingReport.setReportResult(updatedReport.getReportResult());
            existingReport.setInterpretation(updatedReport.getInterpretation());
            existingReport.setPatient(updatedReport.getPatient());
            existingReport.setTestEntity(updatedReport.getTestEntity());
            existingReport.setTestDate(updatedReport.getTestDate());
            existingReport.setUpdatedAt(LocalDateTime.now());
            existingReport.setTenantId(existingReport.getTenantId());

            reportRepository.save(existingReport);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Report updated successfully.");
            apiResponse.setData("report", hospitalMapper.toReportResponse(existingReport));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    @Transactional
    public ApiResponse deleteReport(Long id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            Optional<Report> report = reportRepository.findDetailedById(id);
            if (report.isEmpty()) {
                apiResponse.setMessage("Report not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessReport(current, report.get()) || SecurityUtils.isPatient(current)) {
                apiResponse.setMessage("Access denied for this report.");
                return apiResponse;
            }
            reportRepository.deleteById(id);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Report deleted successfully.");
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public List<Report> getReportsByTestEntityId(Long testId) {
        User current = SecurityUtils.currentUser();
        return reportRepository.findByTestEntityId(testId).stream()
                .filter(r -> SecurityUtils.canAccessReport(current, r))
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

    public List<Report> getReportsByPatientId(Long patientId) {
        User current = SecurityUtils.currentUser();
        if (SecurityUtils.isPatient(current) && (patientId == null || !patientId.equals(current.getId()))) {
            return Collections.emptyList();
        }
        return reportRepository.findByPatientId(patientId).stream()
                .filter(r -> SecurityUtils.canAccessReport(current, r))
                .toList();
    }
}
