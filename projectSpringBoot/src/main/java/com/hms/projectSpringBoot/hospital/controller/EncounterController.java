package com.hms.projectSpringBoot.hospital.controller;

import com.hms.projectSpringBoot.hospital.dto.EncounterRequestDto;
import com.hms.projectSpringBoot.hospital.service.EncounterService;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/encounters")
public class EncounterController {

    @Autowired
    private EncounterService encounterService;

    @GetMapping
    public ResponseEntity<ApiResponse> getAllEncounters() {
        return ResponseEntity.ok(encounterService.getAllEncounters());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getEncounterById(@PathVariable Long id) {
        return ResponseEntity.ok(encounterService.getEncounterById(id));
    }

    @PostMapping
    public ResponseEntity<ApiResponse> createEncounter(@RequestBody EncounterRequestDto dto) {
        return ResponseEntity.ok(encounterService.createEncounter(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateEncounter(@PathVariable Long id, @RequestBody EncounterRequestDto dto) {
        return ResponseEntity.ok(encounterService.updateEncounter(id, dto));
    }
}
