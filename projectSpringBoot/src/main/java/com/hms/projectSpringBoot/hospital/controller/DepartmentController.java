package com.hms.projectSpringBoot.hospital.controller;

import com.hms.projectSpringBoot.hospital.dto.DepartmentRequestDto;
import com.hms.projectSpringBoot.hospital.service.DepartmentService;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @GetMapping("/")
    public ApiResponse getAllDepartments() {
        return departmentService.getAllDepartments();
    }

    @GetMapping("/{id}")
    public ApiResponse getDepartmentById(@PathVariable int id) {
        return departmentService.getDepartmentById(id);
    }

    @PostMapping
    public ApiResponse createDepartment(@RequestBody DepartmentRequestDto department) {
        return departmentService.createDepartment(department);
    }

    @PutMapping("/{id}")
    public ApiResponse updateDepartment(@PathVariable int id, @RequestBody DepartmentRequestDto updatedDepartment) {
        return departmentService.updateDepartment(id, updatedDepartment);
    }

    @DeleteMapping("/{id}")
    public ApiResponse deleteDepartment(@PathVariable int id) {
        return departmentService.deleteDepartment(id);
    }

    @GetMapping("/search")
    public ApiResponse getDepartmentByName(@RequestParam String name) {
        return departmentService.getDepartmentByName(name);
    }
}
