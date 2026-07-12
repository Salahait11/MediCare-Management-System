package com.hms.projectSpringBoot.security.dto;

import com.hms.projectSpringBoot.hospital.entity.Department;
import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.User;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Ensures API responses never expose password hashes via DTOs.
 */
class UserMapperTest {

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    @Test
    void toResponse_omitsPasswordAndMapsDepartment() {
        User user = new User();
        user.setId(7L);
        user.setName("Dr Benali");
        user.setEmail("dr@clinique-atlas.ma");
        user.setPassword("$2a$12$secret-hash-must-not-leak");
        user.setRole(Role.DOCTOR);
        Department d = new Department();
        d.setId(3);
        d.setDepartmentName("Cardiologie");
        user.setDepartment(d);

        UserResponseDto dto = mapper.toResponse(user);

        assertEquals(7L, dto.getId());
        assertEquals("Dr Benali", dto.getName());
        assertEquals(Role.DOCTOR, dto.getRole());
        assertNotNull(dto.getDepartment());
        assertEquals("Cardiologie", dto.getDepartment().getDepartmentName());
        // No password field on DTO type
        assertFalse(hasPasswordField(dto));
    }

    @Test
    void toSummary_isMinimal() {
        User user = new User();
        user.setId(1L);
        user.setName("Patient");
        user.setEmail("p@test.ma");
        user.setPassword("hash");
        user.setRole(Role.PATIENT);
        user.setPatientProfile(com.hms.projectSpringBoot.security.entity.PatientProfile.of(
                user, "AB123456", null));

        UserSummaryDto summary = mapper.toSummary(user);
        assertEquals(1L, summary.getId());
        assertEquals("Patient", summary.getName());
        assertEquals(Role.PATIENT, summary.getRole());
        assertNull(summary.getDoctorSpeciality());
    }

    @Test
    void toResponse_fillsDoctorProfileFields() {
        User user = new User();
        user.setId(3L);
        user.setName("Dr Karim");
        user.setEmail("dr.k@clinique-atlas.ma");
        user.setRole(Role.DOCTOR);
        user.setDoctorProfile(com.hms.projectSpringBoot.security.entity.DoctorProfile.of(
                user, "MD", "Neurologie", "LIC-1"));

        UserResponseDto dto = mapper.toResponse(user);
        assertEquals("MD", dto.getDoctorDegree());
        assertEquals("Neurologie", dto.getDoctorSpeciality());
        assertEquals("LIC-1", dto.getDoctorLicense());
        assertNull(dto.getCin());
    }

    @Test
    void toResponse_fillsPatientProfileFields() {
        User user = new User();
        user.setId(4L);
        user.setName("Omar");
        user.setEmail("patient@clinique-atlas.ma");
        user.setRole(Role.PATIENT);
        user.setPatientProfile(com.hms.projectSpringBoot.security.entity.PatientProfile.of(
                user, "CH880008", "AMO-2026-001"));

        UserResponseDto dto = mapper.toResponse(user);
        assertEquals("CH880008", dto.getCin());
        assertEquals("AMO-2026-001", dto.getAmoNumber());
        assertNull(dto.getDoctorDegree());
    }

    @Test
    void toEntity_mapsRequestWithoutDepartmentGraph() {
        UserRequestDto req = UserRequestDto.builder()
                .name("New")
                .email("new@test.ma")
                .password("Secret1!")
                .role(Role.NURSE)
                .departmentId(2)
                .build();

        User entity = mapper.toEntity(req);
        assertEquals("New", entity.getName());
        assertEquals("Secret1!", entity.getPassword());
        assertEquals(Role.NURSE, entity.getRole());
        assertNull(entity.getDepartment()); // resolved in service
    }

    private static boolean hasPasswordField(Object dto) {
        try {
            dto.getClass().getDeclaredField("password");
            return true;
        } catch (NoSuchFieldException e) {
            return false;
        }
    }
}
