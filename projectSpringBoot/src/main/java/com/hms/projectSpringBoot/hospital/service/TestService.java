package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.dto.HospitalMapper;
import com.hms.projectSpringBoot.hospital.dto.TestSummaryDto;
import com.hms.projectSpringBoot.hospital.entity.TestEntity;
import com.hms.projectSpringBoot.hospital.repository.TestRepository;
import com.hms.projectSpringBoot.security.SecurityUtils;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TestService {

    @Autowired
    private TestRepository testRepository;

    @Autowired
    private HospitalMapper hospitalMapper;

    /**
     * Retourne tous les tests sous forme de DTOs sûrs (pas d'entités JPA directes)
     * pour éviter la LazyInitializationException à la sérialisation JSON.
     */
    @Transactional(readOnly = true)
    public ApiResponse getAllTests() {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            List<TestEntity> tests = testRepository.findAll();
            List<TestSummaryDto> dtos = hospitalMapper.toTestSummaryList(tests);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Tests fetched successfully.");
            apiResponse.setData("tests", dtos);
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    @Transactional(readOnly = true)
    public ApiResponse getTestById(Long id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            Optional<TestEntity> test = testRepository.findById(id);
            if (test.isPresent()) {
                TestSummaryDto dto = hospitalMapper.toTestSummary(test.get());
                apiResponse.setSuccessful(true);
                apiResponse.setMessage("Test fetched successfully.");
                apiResponse.setData("test", dto);
            } else {
                apiResponse.setMessage("Test not found.");
            }
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    @Transactional
    public ApiResponse createTest(TestEntity testEntity) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            testEntity.setTenantId(resolveTenantId(testEntity.getTenantId()));
            testEntity.setCreatedAt(LocalDateTime.now());
            TestEntity createdTest = testRepository.save(testEntity);
            TestSummaryDto dto = hospitalMapper.toTestSummary(createdTest);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Test created successfully.");
            apiResponse.setData("test", dto);
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    @Transactional
    public ApiResponse updateTest(Long id, TestEntity updatedTest) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            Optional<TestEntity> test = testRepository.findById(id);
            if (test.isPresent()) {
                TestEntity existingTest = test.get();
                existingTest.setTestName(updatedTest.getTestName());
                existingTest.setDescription(updatedTest.getDescription());
                existingTest.setResult(updatedTest.getResult());
                existingTest.setInstructions(updatedTest.getInstructions());
                existingTest.setUpdatedAt(LocalDateTime.now());

                testRepository.save(existingTest);
                TestSummaryDto dto = hospitalMapper.toTestSummary(existingTest);
                apiResponse.setSuccessful(true);
                apiResponse.setMessage("Test updated successfully.");
                apiResponse.setData("test", dto);
            } else {
                apiResponse.setMessage("Test not found.");
            }
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    @Transactional
    public ApiResponse deleteTest(Long id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            if (testRepository.existsById(id)) {
                testRepository.deleteById(id);
                apiResponse.setSuccessful(true);
                apiResponse.setMessage("Test deleted successfully.");
            } else {
                apiResponse.setMessage("Test not found.");
            }
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    private String resolveTenantId(String explicitTenantId) {
        if (explicitTenantId != null && !explicitTenantId.isBlank()) {
            return explicitTenantId;
        }
        return SecurityUtils.currentTenantId(SecurityUtils.currentUser());
    }

}
