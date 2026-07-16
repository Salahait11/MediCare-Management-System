package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.dto.BillRequestDto;
import com.hms.projectSpringBoot.hospital.dto.HospitalMapper;
import com.hms.projectSpringBoot.hospital.entity.Bill;
import com.hms.projectSpringBoot.hospital.entity.BillStatus;
import com.hms.projectSpringBoot.hospital.entity.Medicine;
import com.hms.projectSpringBoot.hospital.fiscal.FiscalInvoiceService;
import com.hms.projectSpringBoot.hospital.repository.BillRepository;
import com.hms.projectSpringBoot.hospital.repository.MedicineRepository;
import com.hms.projectSpringBoot.security.SecurityUtils;
import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.repository.UserRepository;
import com.hms.projectSpringBoot.util.ApiResponse;
import com.hms.projectSpringBoot.util.PageResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class BillService {

    private static final ZoneId CASABLANCA = ZoneId.of("Africa/Casablanca");

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private HospitalMapper hospitalMapper;

    @Autowired
    private FiscalInvoiceService fiscalInvoiceService;

    public ApiResponse getAllBills() {
        return getAllBills(0, PageResponses.DEFAULT_SIZE);
    }

    public ApiResponse getAllBills(Integer page, Integer size) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            Pageable pageable = PageResponses.of(page, size, "id", "desc");
            Page<Bill> bills;
            if (SecurityUtils.isPatient(current) && current.getId() != null) {
                bills = billRepository.findByPatientId(current.getId(), pageable);
            } else if (SecurityUtils.isDoctor(current)
                    && !SecurityUtils.isAdmin(current)
                    && !SecurityUtils.isPharmacist(current)
                    && !SecurityUtils.isRole(current, com.hms.projectSpringBoot.security.entity.Role.RECEPTIONIST)) {
                bills = billRepository.findByDoctorId(current.getId(), pageable);
            } else if (SecurityUtils.isPharmacist(current)
                    || SecurityUtils.isAdmin(current)
                    || SecurityUtils.isRole(current, com.hms.projectSpringBoot.security.entity.Role.RECEPTIONIST)) {
                bills = billRepository.findAll(pageable);
            } else {
                bills = Page.empty(pageable);
            }
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Bills fetched successfully.");
            PageResponses.putPageMapped(apiResponse, "bills", bills, hospitalMapper::toBillResponse);
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse getBillById(Long id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            Bill bill = billRepository.findDetailedById(id).orElse(null);
            if (bill == null) {
                apiResponse.setMessage("Bill not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessBill(SecurityUtils.currentUser(), bill)) {
                apiResponse.setMessage("Access denied for this bill.");
                return apiResponse;
            }
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Bill fetched successfully.");
            apiResponse.setData("bill", hospitalMapper.toBillResponse(bill));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    @Transactional
    public ApiResponse createBill(BillRequestDto dto) {
        Bill bill = toBillEntity(dto);
        if (dto.getTvaRate() != null) {
            bill.setTvaRate(dto.getTvaRate());
        }
        if (dto.getClientIce() != null) {
            bill.setClientIce(dto.getClientIce());
        }
        if (dto.getClientIf() != null) {
            bill.setClientIf(dto.getClientIf());
        }
        boolean finalize = dto.getFinalizeFiscal() == null || Boolean.TRUE.equals(dto.getFinalizeFiscal());
        boolean amountIsTtc = dto.getAmountIsTtc() == null || Boolean.TRUE.equals(dto.getAmountIsTtc());
        return createBill(bill, finalize, amountIsTtc, dto.getTvaRate());
    }

    @Transactional
    public ApiResponse createBill(Bill bill) {
        return createBill(bill, true, true, null);
    }

    @Transactional
    public ApiResponse createBill(Bill bill, boolean finalizeFiscal, boolean amountIsTtc, Integer tvaRate) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (SecurityUtils.isPatient(current)) {
                apiResponse.setMessage("Access denied: patients cannot create bills.");
                return apiResponse;
            }
            if (bill.getDoctor() != null && bill.getDoctor().getId() != null) {
                User user = userRepository.findById(bill.getDoctor().getId()).orElse(null);
                if (user == null || user.getRole() == null) {
                    apiResponse.setMessage("User must have a valid role and must exist.");
                    return apiResponse;
                }
                bill.setDoctor(user);
            }
            if (bill.getPatient() != null && bill.getPatient().getId() != null) {
                userRepository.findById(bill.getPatient().getId()).ifPresent(bill::setPatient);
            }
            if (bill.getPharmacist() != null && bill.getPharmacist().getId() != null) {
                userRepository.findById(bill.getPharmacist().getId()).ifPresent(bill::setPharmacist);
            }
            if (bill.getCreatedAt() == null) {
                bill.setCreatedAt(LocalDateTime.now(CASABLANCA));
            }
            bill.setUpdatedAt(LocalDateTime.now(CASABLANCA));
            if (bill.getCurrency() == null || bill.getCurrency().isBlank()) {
                bill.setCurrency("MAD");
            }
            bill.setTenantId(resolveTenantId(current, bill.getTenantId()));

            // Moroccan fiscal finalization: sequential number + HT/TVA/TTC
            if (finalizeFiscal) {
                fiscalInvoiceService.finalizeBill(bill, tvaRate, amountIsTtc);
            }

            billRepository.save(bill);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Bill created successfully.");
            apiResponse.setData("bill", hospitalMapper.toBillResponse(bill));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    @Transactional
    public ApiResponse updateBill(BillRequestDto dto) {
        return updateBill(toBillEntity(dto));
    }

    @Transactional
    public ApiResponse updateBill(Bill updatedBill) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            Bill existing = billRepository.findDetailedById(updatedBill.getId()).orElse(null);
            if (existing == null) {
                apiResponse.setMessage("Bill not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessBill(current, existing)) {
                apiResponse.setMessage("Access denied for this bill.");
                return apiResponse;
            }
            if (SecurityUtils.isPatient(current)) {
                apiResponse.setMessage("Access denied: patients cannot update bills.");
                return apiResponse;
            }
            if (updatedBill.getDoctor() != null && updatedBill.getDoctor().getId() != null) {
                User user = userRepository.findById(updatedBill.getDoctor().getId()).orElse(null);
                if (user == null || user.getRole() == null) {
                    apiResponse.setMessage("User must have a valid role and must exist.");
                    return apiResponse;
                }
                updatedBill.setDoctor(user);
            }
            updatedBill.setTenantId(existing.getTenantId());
            billRepository.save(updatedBill);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Bill updated successfully.");
            apiResponse.setData("updateBill", hospitalMapper.toBillResponse(updatedBill));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    private Bill toBillEntity(BillRequestDto dto) {
        Bill bill = hospitalMapper.toBillEntity(dto);
        Long patientId = dto.resolvePatientId();
        Long doctorId = dto.resolveDoctorId();
        Long pharmacistId = dto.resolvePharmacistId();
        if (patientId != null) {
            User p = new User();
            p.setId(patientId);
            bill.setPatient(p);
        }
        if (doctorId != null) {
            User d = new User();
            d.setId(doctorId);
            bill.setDoctor(d);
        }
        if (pharmacistId != null) {
            User ph = new User();
            ph.setId(pharmacistId);
            bill.setPharmacist(ph);
        }
        if (dto.getMedicineList() != null && !dto.getMedicineList().isEmpty()) {
            List<Medicine> meds = new ArrayList<>();
            for (BillRequestDto.IdRef ref : dto.getMedicineList()) {
                if (ref != null && ref.getId() != null) {
                    medicineRepository.findById(ref.getId()).ifPresent(meds::add);
                }
            }
            bill.setMedicineList(meds);
        } else if (dto.getMedicineIds() != null) {
            List<Medicine> meds = new ArrayList<>();
            for (Long mid : dto.getMedicineIds()) {
                medicineRepository.findById(mid).ifPresent(meds::add);
            }
            bill.setMedicineList(meds);
        }
        return bill;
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
    public ApiResponse deleteBill(Long id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            Bill bill = billRepository.findDetailedById(id).orElse(null);
            if (bill == null) {
                apiResponse.setMessage("Bill not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessBill(current, bill) || SecurityUtils.isPatient(current)) {
                apiResponse.setMessage("Access denied for this bill.");
                return apiResponse;
            }
            billRepository.deleteById(id);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Bill deleted successfully.");
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
        }
        return apiResponse;
    }

    public ApiResponse getBillsByPatientId(Long patientId) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (!SecurityUtils.canQueryAsPatientId(current, patientId)
                    && !SecurityUtils.isPharmacist(current)
                    && !SecurityUtils.isAdmin(current)
                    && !SecurityUtils.isRole(current, com.hms.projectSpringBoot.security.entity.Role.RECEPTIONIST)) {
                apiResponse.setMessage("Access denied for this patient id.");
                return apiResponse;
            }
            if (SecurityUtils.isPatient(current) && !patientId.equals(current.getId())) {
                apiResponse.setMessage("Access denied for this patient id.");
                return apiResponse;
            }
            List<Bill> bills = billRepository.findByPatientId(patientId);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Bills fetched successfully.");
            apiResponse.setData("bills", hospitalMapper.toBillResponseList(bills));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse getBillsByDoctorId(Long doctorId) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (!SecurityUtils.canQueryAsDoctorId(current, doctorId)
                    && !SecurityUtils.isPharmacist(current)) {
                apiResponse.setMessage("Access denied for this doctor id.");
                return apiResponse;
            }
            List<Bill> bills = billRepository.findByDoctorId(doctorId);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Bills fetched successfully.");
            apiResponse.setData("bills", hospitalMapper.toBillResponseList(bills));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse getBillsByPharmacistId(Long pharmacistId) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (SecurityUtils.isPharmacist(current)
                    && (pharmacistId == null || !pharmacistId.equals(current.getId()))
                    && !SecurityUtils.isAdmin(current)) {
                apiResponse.setMessage("Access denied for this pharmacist id.");
                return apiResponse;
            }
            if (SecurityUtils.isPatient(current)) {
                apiResponse.setMessage("Access denied.");
                return apiResponse;
            }
            List<Bill> bills = billRepository.findByPharmacistId(pharmacistId);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Bills fetched successfully.");
            apiResponse.setData("bill", hospitalMapper.toBillResponseList(bills));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    // ─── Partial Payment ───

    @Transactional
    public ApiResponse addPayment(Long billId, Long amount, String method, String reference, String notes) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }

            Bill bill = billRepository.findById(billId).orElse(null);
            if (bill == null) {
                apiResponse.setMessage("Bill not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessBill(current, bill)) {
                apiResponse.setMessage("Access denied for this bill.");
                return apiResponse;
            }

            if (bill.getStatus().isTerminal()) {
                apiResponse.setMessage("Cannot add payment to a " + bill.getStatus() + " bill.");
                return apiResponse;
            }

            if (amount == null || amount <= 0) {
                apiResponse.setMessage("Invalid payment amount.");
                return apiResponse;
            }

            long paidBefore = bill.getAmountPaid();
            long totalAmount = bill.getTotalAmount();
            long newPaid = paidBefore + amount;

            if (newPaid > totalAmount) {
                apiResponse.setMessage("Payment exceeds total amount due (" + (totalAmount - paidBefore) + " MAD remaining).");
                return apiResponse;
            }

            bill.setAmountPaid((int) newPaid);
            
            // Update status based on payment
            if (newPaid >= totalAmount) {
                bill.setStatus(BillStatus.PAID);
            } else if (newPaid > 0) {
                bill.setStatus(BillStatus.PARTIALLY_PAID);
            }
            
            bill.setUpdatedAt(LocalDateTime.now());
            billRepository.save(bill);

            // TODO: Create Payment entity record for audit trail
            // Payment payment = new Payment();
            // payment.setBill(bill);
            // payment.setAmount(amount);
            // payment.setMethod(method);
            // payment.setReference(reference);
            // payment.setNotes(notes);
            // payment.setCreatedBy(current);
            // paymentRepository.save(payment);

            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Payment of " + amount + " MAD recorded. " + 
                (bill.getStatus() == BillStatus.PAID ? "Bill fully paid." : "Remaining: " + (totalAmount - newPaid) + " MAD"));
            apiResponse.setData("bill", hospitalMapper.toBillResponse(bill));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }
}
