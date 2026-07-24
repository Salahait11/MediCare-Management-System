package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.dto.HospitalMapper;
import com.hms.projectSpringBoot.hospital.entity.Prescription;
import com.hms.projectSpringBoot.hospital.repository.PrescriptionRepository;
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
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private com.hms.projectSpringBoot.hospital.repository.MedicineRepository medicineRepository;

    @Autowired
    private com.hms.projectSpringBoot.hospital.repository.TestRepository testRepository;

    @Autowired
    private HospitalMapper hospitalMapper;

    public ApiResponse getAllPrescriptions() {
        return getAllPrescriptions(0, PageResponses.DEFAULT_SIZE);
    }

    public ApiResponse getAllPrescriptions(Integer page, Integer size) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            Pageable pageable = PageResponses.of(page, size, "id", "desc");
            Page<Prescription> prescriptions;
            if (SecurityUtils.isPatient(current) && current.getId() != null) {
                prescriptions = prescriptionRepository.findByPatient_Id(current.getId(), pageable);
            } else if (SecurityUtils.isDoctor(current)
                    && !SecurityUtils.isAdmin(current)
                    && !SecurityUtils.isRole(current, com.hms.projectSpringBoot.security.entity.Role.NURSE)
                    && !SecurityUtils.isPharmacist(current)) {
                prescriptions = prescriptionRepository.findByDoctor_Id(current.getId(), pageable);
            } else if (SecurityUtils.isAdmin(current)
                    || SecurityUtils.isRole(current, com.hms.projectSpringBoot.security.entity.Role.NURSE)
                    || SecurityUtils.isPharmacist(current)) {
                prescriptions = prescriptionRepository.findAll(pageable);
            } else {
                prescriptions = Page.empty(pageable);
            }
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Prescriptions fetched successfully.");
            PageResponses.putPageMapped(apiResponse, "prescriptions", prescriptions, hospitalMapper::toPrescriptionResponse);
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
        }
        return apiResponse;
    }

    public ApiResponse getPrescriptionById(Long id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            Prescription prescription = prescriptionRepository.findDetailedById(id).orElse(null);
            if (prescription == null) {
                apiResponse.setMessage("Prescription not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessPrescription(SecurityUtils.currentUser(), prescription)) {
                apiResponse.setMessage("Access denied for this prescription.");
                return apiResponse;
            }
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Prescription fetched successfully.");
            apiResponse.setData("prescription", hospitalMapper.toPrescriptionResponse(prescription));
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
        }
        return apiResponse;
    }

    @Transactional
    public ApiResponse createPrescription(Prescription prescription) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (SecurityUtils.isPatient(current)) {
                apiResponse.setMessage("Access denied: patients cannot create prescriptions.");
                return apiResponse;
            }
            if (SecurityUtils.isDoctor(current) && !SecurityUtils.isAdmin(current)) {
                prescription.setDoctor(current);
            }
            prescription.setTenantId(resolveTenantId(current, prescription.getTenantId()));
            prescription.setCreatedAt(LocalDateTime.now());
            if (prescription.getPrescriptionDate() == null) {
                prescription.setPrescriptionDate(new Date());
            }

            // Link existing medicines
            if (prescription.getMedicines() != null && !prescription.getMedicines().isEmpty()) {
                List<Long> medIds = prescription.getMedicines().stream()
                        .map(com.hms.projectSpringBoot.hospital.entity.Medicine::getId)
                        .filter(id -> id != 0)
                        .collect(Collectors.toList());
                if (!medIds.isEmpty()) {
                    List<com.hms.projectSpringBoot.hospital.entity.Medicine> managedMeds = medicineRepository.findAllById(medIds);
                    prescription.setMedicines(managedMeds);
                }
            }

            // Link existing tests
            if (prescription.getTestEntityList() != null && !prescription.getTestEntityList().isEmpty()) {
                List<Long> testIds = prescription.getTestEntityList().stream()
                        .map(com.hms.projectSpringBoot.hospital.entity.TestEntity::getId)
                        .filter(id -> id != 0)
                        .collect(Collectors.toList());
                if (!testIds.isEmpty()) {
                    List<com.hms.projectSpringBoot.hospital.entity.TestEntity> managedTests = testRepository.findAllById(testIds);
                    prescription.setTestEntityList(managedTests);
                }
            }

            Prescription createdPrescription = prescriptionRepository.save(prescription);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Prescription created successfully.");
            apiResponse.setData("prescription", hospitalMapper.toPrescriptionResponse(createdPrescription));
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
        }
        return apiResponse;
    }

    @Transactional
    public ApiResponse updatePrescriptionStatus(Long id, String newStatus, String notes) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            Prescription prescription = prescriptionRepository.findDetailedById(id).orElse(null);
            if (prescription == null) {
                apiResponse.setMessage("Prescription not found.");
                return apiResponse;
            }
            prescription.setStatus(newStatus);
            if (notes != null && !notes.isBlank()) {
                prescription.setNotes(notes);
            }
            prescription.setUpdatedAt(LocalDateTime.now());
            Prescription saved = prescriptionRepository.save(prescription);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Prescription status updated to " + newStatus + ".");
            apiResponse.setData("prescription", hospitalMapper.toPrescriptionResponse(saved));
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
        }
        return apiResponse;
    }

    @Transactional
    public ApiResponse updatePrescription(Long id, Prescription updatedPrescription) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            Prescription prescription = prescriptionRepository.findDetailedById(id).orElse(null);
            if (prescription == null) {
                apiResponse.setMessage("Prescription not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessPrescription(current, prescription)
                    || SecurityUtils.isPatient(current)) {
                apiResponse.setMessage("Access denied for this prescription.");
                return apiResponse;
            }
            prescription.setPrescriptionDate(updatedPrescription.getPrescriptionDate());
            prescription.setNotes(updatedPrescription.getNotes());
            prescription.setDoctor(updatedPrescription.getDoctor());
            prescription.setPatient(updatedPrescription.getPatient());
            prescription.setMedicines(updatedPrescription.getMedicines());
            prescription.setUpdatedAt(LocalDateTime.now());
            prescription.setTenantId(prescription.getTenantId());
            Prescription savedPrescription = prescriptionRepository.save(prescription);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Prescription updated successfully.");
            apiResponse.setData("prescription", hospitalMapper.toPrescriptionResponse(savedPrescription));
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
        }
        return apiResponse;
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

    @Transactional
    public ApiResponse deletePrescription(Long id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            Prescription prescription = prescriptionRepository.findDetailedById(id).orElse(null);
            if (prescription == null) {
                apiResponse.setMessage("Prescription not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessPrescription(current, prescription)
                    || SecurityUtils.isPatient(current)) {
                apiResponse.setMessage("Access denied for this prescription.");
                return apiResponse;
            }
            prescriptionRepository.deleteById(id);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Prescription deleted successfully.");
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
        }
        return apiResponse;
    }

    public ApiResponse getPrescriptionsByDoctor(Long doctorId) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (!SecurityUtils.canQueryAsDoctorId(current, doctorId)
                    && !SecurityUtils.isPharmacist(current)
                    && !SecurityUtils.isRole(current, com.hms.projectSpringBoot.security.entity.Role.NURSE)) {
                apiResponse.setMessage("Access denied for this doctor id.");
                return apiResponse;
            }
            List<Prescription> prescriptions = prescriptionRepository.findByDoctor_Id(doctorId);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Prescriptions fetched successfully.");
            apiResponse.setData("prescriptions", hospitalMapper.toPrescriptionResponseList(prescriptions));
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
        }
        return apiResponse;
    }

    public ApiResponse getPrescriptionsByPatient(Long patientId) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (SecurityUtils.isPatient(current) && !patientId.equals(current.getId())) {
                apiResponse.setMessage("Access denied for this patient id.");
                return apiResponse;
            }
            if (!SecurityUtils.canQueryAsPatientId(current, patientId)
                    && !SecurityUtils.isPharmacist(current)
                    && !SecurityUtils.isDoctor(current)
                    && !SecurityUtils.isRole(current, com.hms.projectSpringBoot.security.entity.Role.NURSE)
                    && !SecurityUtils.isAdmin(current)) {
                apiResponse.setMessage("Access denied for this patient id.");
                return apiResponse;
            }
            List<Prescription> prescriptions = prescriptionRepository.findByPatient_Id(patientId);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Prescriptions fetched successfully.");
            apiResponse.setData("prescriptions", hospitalMapper.toPrescriptionResponseList(prescriptions));
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
        }
        return apiResponse;
    }

    public ApiResponse getPrescriptionsByDate(Date prescriptionDate) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            List<Prescription> prescriptions = prescriptionRepository.findByPrescriptionDate(prescriptionDate);
            prescriptions = prescriptions.stream()
                    .filter(rx -> SecurityUtils.canAccessPrescription(current, rx))
                    .collect(Collectors.toList());
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Prescriptions fetched successfully.");
            apiResponse.setData("prescriptions", hospitalMapper.toPrescriptionResponseList(prescriptions));
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
        }
        return apiResponse;
    }
}
