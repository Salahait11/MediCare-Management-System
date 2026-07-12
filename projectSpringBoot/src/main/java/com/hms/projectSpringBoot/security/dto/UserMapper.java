package com.hms.projectSpringBoot.security.dto;

import com.hms.projectSpringBoot.hospital.dto.DepartmentSummaryDto;
import com.hms.projectSpringBoot.hospital.entity.Department;
import com.hms.projectSpringBoot.security.entity.DoctorProfile;
import com.hms.projectSpringBoot.security.entity.NurseProfile;
import com.hms.projectSpringBoot.security.entity.PatientProfile;
import com.hms.projectSpringBoot.security.entity.User;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

import org.mapstruct.Builder;

/**
 * Maps {@link User} + role profiles ↔ flat API DTOs (FE unchanged).
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, builder = @Builder(disableBuilder = true))
public interface UserMapper {

    @Mapping(target = "department", source = "department", qualifiedByName = "userDepartmentSummary")
    @Mapping(target = "cin", ignore = true)
    @Mapping(target = "amoNumber", ignore = true)
    @Mapping(target = "doctorDegree", ignore = true)
    @Mapping(target = "doctorSpeciality", ignore = true)
    @Mapping(target = "doctorLicense", ignore = true)
    @Mapping(target = "nurseDegree", ignore = true)
    @Mapping(target = "nurseSpeciality", ignore = true)
    @Mapping(target = "nurseLicense", ignore = true)
    UserResponseDto toResponse(User user);

    @Mapping(target = "doctorSpeciality", ignore = true)
    UserSummaryDto toSummary(User user);

    List<UserResponseDto> toResponseList(List<User> users);

    List<UserSummaryDto> toSummaryList(List<User> users);

    /**
     * Request → entity skeleton. Password / department / profiles resolved in service.
     */
    @Mapping(target = "id", source = "id")
    @Mapping(target = "password", source = "password")
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "doctorProfile", ignore = true)
    @Mapping(target = "nurseProfile", ignore = true)
    @Mapping(target = "patientProfile", ignore = true)
    User toEntity(UserRequestDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "department", ignore = true)
    @Mapping(target = "role", ignore = true) // only ADMIN may change role (service layer)
    @Mapping(target = "doctorProfile", ignore = true)
    @Mapping(target = "nurseProfile", ignore = true)
    @Mapping(target = "patientProfile", ignore = true)
    void updateEntityFromRequest(UserRequestDto dto, @MappingTarget User user);

    @AfterMapping
    default void fillResponseProfiles(User user, @MappingTarget UserResponseDto dto) {
        if (user == null || dto == null) {
            return;
        }
        PatientProfile patient = user.getPatientProfile();
        if (patient != null) {
            dto.setCin(patient.getCin());
            dto.setAmoNumber(patient.getAmoNumber());
        }
        DoctorProfile doctor = user.getDoctorProfile();
        if (doctor != null) {
            dto.setDoctorDegree(doctor.getDegree());
            dto.setDoctorSpeciality(doctor.getSpeciality());
            dto.setDoctorLicense(doctor.getLicense());
        }
        NurseProfile nurse = user.getNurseProfile();
        if (nurse != null) {
            dto.setNurseDegree(nurse.getDegree());
            dto.setNurseSpeciality(nurse.getSpeciality());
            dto.setNurseLicense(nurse.getLicense());
        }
    }

    @AfterMapping
    default void fillSummaryProfiles(User user, @MappingTarget UserSummaryDto dto) {
        if (user == null || dto == null) {
            return;
        }
        DoctorProfile doctor = user.getDoctorProfile();
        if (doctor != null) {
            dto.setDoctorSpeciality(doctor.getSpeciality());
        }
    }

    @Named("userDepartmentSummary")
    default DepartmentSummaryDto mapDepartment(Department department) {
        if (department == null) {
            return null;
        }
        return DepartmentSummaryDto.builder()
                .id(department.getId())
                .departmentName(department.getDepartmentName())
                .description(department.getDescription())
                .build();
    }
}
