package com.hms.projectSpringBoot.hospital.controller;

import com.hms.projectSpringBoot.hospital.dto.FiscalProfileDto;
import com.hms.projectSpringBoot.hospital.entity.Bill;
import com.hms.projectSpringBoot.hospital.fiscal.FiscalInvoiceService;
import com.hms.projectSpringBoot.hospital.repository.BillRepository;
import com.hms.projectSpringBoot.security.SecurityUtils;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Moroccan fiscal module API — profile ICE/IF, finalize invoices, credit notes.
 */
@RestController
@RequestMapping("/api/fiscal")
public class FiscalController {

    private final FiscalInvoiceService fiscalInvoiceService;
    private final BillRepository billRepository;

    public FiscalController(FiscalInvoiceService fiscalInvoiceService, BillRepository billRepository) {
        this.fiscalInvoiceService = fiscalInvoiceService;
        this.billRepository = billRepository;
    }

    @GetMapping("/profile")
    public ApiResponse getProfile() {
        return fiscalInvoiceService.getProfile();
    }

    @PutMapping("/profile")
    public ApiResponse updateProfile(@RequestBody FiscalProfileDto dto) {
        return fiscalInvoiceService.updateProfile(dto);
    }

    @GetMapping("/checklist")
    public ApiResponse checklist() {
        return fiscalInvoiceService.legalChecklist();
    }

    /** Finalize an existing draft bill: assign FAC-YYYY-###### + HT/TVA/TTC. */
    @PostMapping("/bills/{id}/finalize")
    public ApiResponse finalizeBill(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, Object> body) {
        ApiResponse res = new ApiResponse();
        if (SecurityUtils.isPatient(SecurityUtils.currentUser())) {
            return res.error("Access denied");
        }
        Bill bill = billRepository.findDetailedById(id).orElse(null);
        if (bill == null) {
            return res.error("Bill not found");
        }
        Integer tva = null;
        boolean amountIsTtc = true;
        if (body != null) {
            if (body.get("tvaRate") instanceof Number n) {
                tva = n.intValue();
            }
            if (body.get("amountIsTtc") instanceof Boolean b) {
                amountIsTtc = b;
            }
        }
        try {
            fiscalInvoiceService.finalizeBill(bill, tva, amountIsTtc);
            billRepository.save(bill);
            res.setData("invoiceNumber", bill.getInvoiceNumber());
            res.setData("amountHt", bill.getAmountHt());
            res.setData("amountTva", bill.getAmountTva());
            res.setData("amountTtc", bill.getAmountTtc());
            res.setData("tvaRate", bill.getTvaRate());
            res.setData("sellerSnapshot", bill.getSellerSnapshot());
            res.setData("fiscalFinalized", bill.isFiscalFinalized());
            res.success("Invoice finalized");
            return res;
        } catch (Exception e) {
            return res.error(e.getMessage());
        }
    }

    /** Create a Moroccan credit note (facture d'avoir) against an issued invoice. */
    @PostMapping("/bills/{id}/credit-note")
    public ApiResponse creditNote(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        return fiscalInvoiceService.createCreditNote(id, reason);
    }
}
