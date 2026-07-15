package com.hms.projectSpringBoot.hospital.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;
import java.sql.Time;

/**
 * Write model. Accepts either flat ids ({@code doctorId}) or nested FE payload
 * ({@code doctor: { id }}) for backward compatibility.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AppointmentRequestDto {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String gender;
    private String age;
    private Date birthday;
    private Date date;
    private Time time;
    private String notes;
    private String status;
    private Long requestedById;
    private Long doctorId;
    private IdRef requestedBy;
    private IdRef doctor;

    public Long resolveRequestedById() {
        if (requestedById != null) {
            return requestedById;
        }
        return requestedBy != null ? requestedBy.getId() : null;
    }

    public Long resolveDoctorId() {
        if (doctorId != null) {
            return doctorId;
        }
        return doctor != null ? doctor.getId() : null;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class IdRef {
        private Long id;
    }
}
