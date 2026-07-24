package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.dto.EncounterRequestDto;
import com.hms.projectSpringBoot.hospital.dto.EncounterResponseDto;
import com.hms.projectSpringBoot.hospital.dto.HospitalMapper;
import com.hms.projectSpringBoot.hospital.entity.Bill;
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

    @Autowired
    private com.hms.projectSpringBoot.hospital.repository.BillRepository billRepository;

    @Autowired
    private com.hms.projectSpringBoot.hospital.fiscal.FiscalInvoiceService fiscalInvoiceService;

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
            EncounterResponseDto encounterDto = hospitalMapper.toEncounterResponse(encounter);
            enrichWithInvoice(encounterDto, findLinkedBill(encounter));
            apiResponse.setData("encounter", encounterDto);
            return apiResponse;
        } catch (Exception e) {
            e.printStackTrace();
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
                appointmentRepository.findById(dto.getAppointmentId()).ifPresent(app -> {
                    encounter.setAppointment(app);
                    if (encounter.getPatient() == null || encounter.getPatient().getRole() != com.hms.projectSpringBoot.security.entity.Role.PATIENT) {
                        if (app.getRequestedBy() != null && com.hms.projectSpringBoot.security.entity.Role.PATIENT.equals(app.getRequestedBy().getRole())) {
                            encounter.setPatient(app.getRequestedBy());
                        } else if (app.getEmail() != null && !app.getEmail().isBlank()) {
                            userRepository.findByEmail(app.getEmail()).ifPresent(p -> {
                                if (com.hms.projectSpringBoot.security.entity.Role.PATIENT.equals(p.getRole())) {
                                    encounter.setPatient(p);
                                }
                            });
                        }
                    }
                });
            }

            if (encounter.getStatus() == null) {
                encounter.setStatus(EncounterStatus.PLANNED);
            }
            if (encounter.getEncounterDate() == null) {
                encounter.setEncounterDate(LocalDateTime.now());
            }

            encounterRepository.save(encounter);
            Bill generatedBill = null;
            if (encounter.getStatus() == EncounterStatus.COMPLETED) {
                generatedBill = generateConsultationInvoice(encounter);
            }
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Encounter created successfully.");
            EncounterResponseDto encounterDto = hospitalMapper.toEncounterResponse(encounter);
            enrichWithInvoice(encounterDto, generatedBill != null ? generatedBill : findLinkedBill(encounter));
            apiResponse.setData("encounter", encounterDto);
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
            Encounter existing = encounterRepository.findByIdWithRelations(id);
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
            Bill generatedBill = null;
            if (existing.getStatus() == EncounterStatus.COMPLETED) {
                generatedBill = generateConsultationInvoice(existing);
            }
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Encounter updated successfully.");
            EncounterResponseDto encounterDto = hospitalMapper.toEncounterResponse(existing);
            enrichWithInvoice(encounterDto, generatedBill != null ? generatedBill : findLinkedBill(existing));
            apiResponse.setData("encounter", encounterDto);
            return apiResponse;
        } catch (Exception e) {
            e.printStackTrace();
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    /**
     * Auto-generates a consultation invoice when an encounter reaches COMPLETED status.
     * Idempotent: skips generation if a bill already exists for this encounter.
     *
     * @return the newly created Bill, or null if already existed / skipped
     */
    private Bill generateConsultationInvoice(Encounter encounter) {
        if (encounter == null || encounter.getPatient() == null) {
            return null;
        }
        // Robust dedup: use encounterId FK (not description string)
        if (billRepository.existsByEncounterId(encounter.getId())) {
            return null;
        }

        Bill bill = new Bill();
        bill.setTenantId(resolveTenantId(SecurityUtils.currentUser(), encounter.getTenantId()));
        bill.setPatient(encounter.getPatient());
        bill.setDoctor(encounter.getDoctor());
        bill.setEncounterId(encounter.getId());
        bill.setName(encounter.getPatient().getName() != null ? encounter.getPatient().getName() : "Patient");
        bill.setEmail(encounter.getPatient().getEmail());
        bill.setPhone(encounter.getPatient().getCell());
        bill.setInvoiceDate(new java.sql.Date(System.currentTimeMillis()));
        bill.setStatus(com.hms.projectSpringBoot.hospital.entity.BillStatus.PENDING);
        bill.setDescription("Facture Consultation Médicale (#" + encounter.getId() + ")");
        bill.setCurrency("MAD");
        bill.setCreatedAt(LocalDateTime.now());

        // HT = 300 MAD, TVA 20%, TTC = 360 MAD
        bill.setAmountHt(300);
        bill.setTvaRate(20);
        bill.setAmountTva(60);
        bill.setAmountTtc(360);
        bill.setTotalAmount(360);
        bill.setBalance(360);

        try {
            fiscalInvoiceService.finalizeBill(bill, 20, false);
        } catch (Exception fiscalEx) {
            // Fiscal finalization failed (e.g. missing profile or duplicate number):
            // keep the bill without an invoice number — it will appear in admin list as PENDING.
            bill.setInvoiceNumber(null);
            bill.setFiscalFinalized(false);
            bill.setStatus(com.hms.projectSpringBoot.hospital.entity.BillStatus.PENDING);
        }
        try {
            billRepository.save(bill);
        } catch (Exception saveEx) {
            // Log and swallow — don't fail the encounter update because of billing issues
            org.slf4j.LoggerFactory.getLogger(getClass())
                .error("Failed to save auto-generated consultation bill for encounter {}: {}",
                       encounter.getId(), saveEx.getMessage());
            return null;
        }
        return bill;
    }

    /** Fetch the linked bill for an already-completed encounter (for GET responses). */
    private Bill findLinkedBill(Encounter encounter) {
        if (encounter == null || encounter.getStatus() != EncounterStatus.COMPLETED) {
            return null;
        }
        return billRepository.findByEncounterId(encounter.getId()).orElse(null);
    }

    /** Enrich an EncounterResponseDto with invoice data from its linked Bill. */
    private void enrichWithInvoice(EncounterResponseDto dto, Bill bill) {
        if (dto == null || bill == null) {
            return;
        }
        dto.setInvoiceId(bill.getId());
        dto.setInvoiceNumber(bill.getInvoiceNumber());
        dto.setInvoiceAmountHt(bill.getAmountHt());
        dto.setInvoiceTvaRate(bill.getTvaRate());
        dto.setInvoiceAmountTva(bill.getAmountTva());
        dto.setInvoiceAmountTtc(bill.getAmountTtc());
        dto.setInvoiceStatus(bill.getStatus() != null ? bill.getStatus().name() : null);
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
