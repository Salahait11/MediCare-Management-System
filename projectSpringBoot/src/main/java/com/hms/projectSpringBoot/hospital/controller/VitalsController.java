package com.hms.projectSpringBoot.hospital.controller;

import com.hms.projectSpringBoot.hospital.entity.Vitals;
import com.hms.projectSpringBoot.hospital.service.VitalsService;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vitals")
public class VitalsController {

    @Autowired
    private VitalsService vitalsService;

    @PostMapping
    public ApiResponse saveVitals(@RequestBody Vitals vitals) {
        return vitalsService.saveVitals(vitals);
    }

    @GetMapping("/patient/{patientId}")
    public ApiResponse getVitalsByPatientId(@PathVariable Long patientId) {
        return vitalsService.getVitalsByPatientId(patientId);
    }

    @GetMapping("/patient/{patientId}/latest")
    public ApiResponse getLatestVitals(@PathVariable Long patientId) {
        return vitalsService.getLatestVitals(patientId);
    }
}
