package com.hms.projectSpringBoot.hospital.controller;

import com.hms.projectSpringBoot.hospital.dto.BillRequestDto;
import com.hms.projectSpringBoot.hospital.service.BillService;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bills")
public class BillController {

    @Autowired
    private BillService billService;

    @GetMapping("/")
    public ApiResponse getAllBills(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return billService.getAllBills(page, size);
    }

    @GetMapping("/{id}")
    public ApiResponse getBillById(@PathVariable Long id) {
        return billService.getBillById(id);
    }

    @PostMapping("/create")
    public ApiResponse createBill(@RequestBody BillRequestDto bill) {
        return billService.createBill(bill);
    }

    @PutMapping("/{id}")
    public ApiResponse updateBill(@RequestBody BillRequestDto bill) {
        return billService.updateBill(bill);
    }

    @DeleteMapping("/{id}")
    public ApiResponse deleteBill(@PathVariable Long id) {
        return billService.deleteBill(id);
    }

    @GetMapping("/getBillsByPatientId")
    public ApiResponse getBillsByPatientId(@RequestParam Long patientId) {
        return billService.getBillsByPatientId(patientId);
    }

    @GetMapping("/getBillsByDoctorId")
    public ApiResponse getBillsByDoctorId(@PathVariable Long doctorId) {
        return billService.getBillsByDoctorId(doctorId);
    }

    @GetMapping("/getBillsByPharmacistId")
    public ApiResponse getBillsByPharmacistId(@PathVariable Long pharmacistId) {
        return billService.getBillsByPharmacistId(pharmacistId);
    }
}
