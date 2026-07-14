package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.dto.DepartmentRequestDto;
import com.hms.projectSpringBoot.hospital.dto.DepartmentSummaryDto;
import com.hms.projectSpringBoot.hospital.dto.HospitalMapper;
import com.hms.projectSpringBoot.hospital.entity.Department;
import com.hms.projectSpringBoot.hospital.repository.DepartmentRepository;
import com.hms.projectSpringBoot.security.SecurityUtils;
import com.hms.projectSpringBoot.security.repository.UserRepository;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HospitalMapper hospitalMapper;

    public ApiResponse getAllDepartments() {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            List<Department> departments = departmentRepository.findAll();
            List<DepartmentSummaryDto> dtoList = hospitalMapper.toDepartmentResponseList(departments);
            dtoList.forEach(dto -> dto.setStaffCount(userRepository.countByDepartment_Id(dto.getId())));
            
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Departments fetched successfully.");
            apiResponse.setData("departments", dtoList);
        } catch (Exception e) {
            apiResponse.setMessage("Error fetching departments: " + e.getMessage());
        }
        return apiResponse;
    }

    public ApiResponse getDepartmentById(int id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            Optional<Department> departmentOpt = departmentRepository.findById(id);
            if (departmentOpt.isPresent()) {
                apiResponse.setSuccessful(true);
                apiResponse.setMessage("Department fetched successfully.");
                apiResponse.setData("department", hospitalMapper.toDepartmentResponse(departmentOpt.get()));
            } else {
                apiResponse.setMessage("Department not found.");
            }
        } catch (Exception e) {
            apiResponse.setMessage("Error fetching department: " + e.getMessage());
        }
        return apiResponse;
    }

    public ApiResponse createDepartment(DepartmentRequestDto dto) {
        return createDepartment(hospitalMapper.toDepartmentEntity(dto));
    }

    public ApiResponse createDepartment(Department department) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            department.setTenantId(resolveTenantId(department.getTenantId()));
            Department savedDepartment = departmentRepository.save(department);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Department created successfully.");
            apiResponse.setData("department", hospitalMapper.toDepartmentResponse(savedDepartment));
        } catch (Exception e) {
            apiResponse.setMessage("Error creating department: " + e.getMessage());
        }
        return apiResponse;
    }

    public ApiResponse updateDepartment(int id, Department updatedDepartment) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            return departmentRepository.findById(id).map(department -> {
                department.setDepartmentName(updatedDepartment.getDepartmentName());
                department.setDescription(updatedDepartment.getDescription());
                department.setUsers(updatedDepartment.getUsers());
                Department savedDepartment = departmentRepository.save(department);
                apiResponse.setSuccessful(true);
                apiResponse.setMessage("Department updated successfully.");
                apiResponse.setData("department", hospitalMapper.toDepartmentResponse(savedDepartment));
                return apiResponse;
            }).orElseGet(() -> {
                apiResponse.setMessage("Department not found.");
                return apiResponse;
            });
        } catch (Exception e) {
            apiResponse.setMessage("Error updating department: " + e.getMessage());
        }
        return apiResponse;
    }

    private String resolveTenantId(String explicitTenantId) {
        if (explicitTenantId != null && !explicitTenantId.isBlank()) {
            return explicitTenantId;
        }
        return SecurityUtils.currentTenantId(SecurityUtils.currentUser());
    }

    public ApiResponse updateDepartment(int id, DepartmentRequestDto dto) {
        return updateDepartment(id, hospitalMapper.toDepartmentEntity(dto));
    }

    public ApiResponse deleteDepartment(int id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            Optional<Department> opt = departmentRepository.findById(id);
            if (opt.isEmpty()) {
                apiResponse.setMessage("Department not found.");
                return apiResponse;
            }
            // COUNT instead of loading users (LAZY collection)
            long staffCount = userRepository.countByDepartment_Id(id);
            if (staffCount > 0) {
                apiResponse.setMessage("ERROR_DEPT_HAS_STAFF:" + staffCount);
                return apiResponse;
            }
            departmentRepository.deleteById(id);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Department deleted successfully.");
        } catch (Exception e) {
            apiResponse.setMessage("Error deleting department: " + e.getMessage());
        }
        return apiResponse;
    }

    public ApiResponse getDepartmentByName(String departmentName) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            Department department = departmentRepository.findByDepartmentName(departmentName);
            if (department != null) {
                apiResponse.setSuccessful(true);
                apiResponse.setMessage("Department fetched successfully.");
                apiResponse.setData("department", hospitalMapper.toDepartmentResponse(department));
            } else {
                apiResponse.setMessage("Department not found.");
            }
        } catch (Exception e) {
            apiResponse.setMessage("Error fetching department by name: " + e.getMessage());
        }
        return apiResponse;
    }
}
