package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.dto.AppointmentRequestDto;
import com.hms.projectSpringBoot.hospital.dto.HospitalMapper;
import com.hms.projectSpringBoot.hospital.entity.Appointment;
import com.hms.projectSpringBoot.hospital.repository.AppointmentRepository;
import com.hms.projectSpringBoot.security.SecurityUtils;
import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.repository.UserRepository;
import com.hms.projectSpringBoot.util.ApiResponse;
import com.hms.projectSpringBoot.util.PageResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HospitalMapper hospitalMapper;

    @Autowired
    private AppointmentReminderService appointmentReminderService;

    public ApiResponse getAllAppointments() {
        return getAllAppointments(0, PageResponses.DEFAULT_SIZE);
    }

    public ApiResponse getAllAppointments(Integer page, Integer size) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }

            Pageable pageable = PageResponses.of(page, size, "id", "desc");
            Page<Appointment> appointments;
            if (SecurityUtils.canViewAllAppointments(current)) {
                appointments = appointmentRepository.findAll(pageable);
            } else if (SecurityUtils.isDoctor(current)) {
                appointments = appointmentRepository.findByDoctorId(current.getId(), pageable);
            } else if (SecurityUtils.isPatient(current)) {
                String email = current.getEmail() != null ? current.getEmail() : "";
                appointments = appointmentRepository.findAccessibleForPatient(
                        current.getId(), email, pageable);
            } else {
                appointments = Page.empty(pageable);
            }

            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Appointments fetched successfully.");
            PageResponses.putPageMapped(apiResponse, "appointments", appointments, hospitalMapper::toAppointmentResponse);
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse getAppointmentById(Long id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            Appointment appointment = appointmentRepository.findDetailedById(id).orElse(null);
            if (appointment == null) {
                apiResponse.setMessage("Appointment not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessAppointment(current, appointment)) {
                apiResponse.setMessage("Access denied for this appointment.");
                return apiResponse;
            }
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Appointment fetched successfully.");
            apiResponse.setData("appointment", hospitalMapper.toAppointmentResponse(appointment));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse getReminderById(Long id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            Appointment appointment = appointmentRepository.findDetailedById(id).orElse(null);
            if (appointment == null) {
                apiResponse.setMessage("Appointment not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessAppointment(current, appointment)) {
                apiResponse.setMessage("Access denied for this appointment.");
                return apiResponse;
            }
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Reminder payload generated successfully.");
            apiResponse.setData("reminder", appointmentReminderService.buildReminderPayload(appointment));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse createAppointment(AppointmentRequestDto dto) {
        return createAppointment(toAppointmentEntity(dto));
    }

    public ApiResponse createAppointment(Appointment appointment) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            appointment.setTenantId(resolveTenantId(current, appointment.getTenantId()));
            // Authenticated patient cannot create RDV under another user id
            if (SecurityUtils.isPatient(current)) {
                appointment.setRequestedBy(current);
            } else if (appointment.getRequestedBy() != null && appointment.getRequestedBy().getId() != null) {
                User user = userRepository.findById(appointment.getRequestedBy().getId()).orElse(null);
                if (user == null || user.getRole() == null) {
                    apiResponse.setMessage("User must have a valid role and must exist.");
                    return apiResponse;
                }
                appointment.setRequestedBy(user);
            }
            if (appointment.getDoctor() != null && appointment.getDoctor().getId() == null) {
                appointment.setDoctor(null);
            } else if (appointment.getDoctor() != null && appointment.getDoctor().getId() != null) {
                userRepository.findById(appointment.getDoctor().getId())
                        .ifPresent(appointment::setDoctor);
            }
            // Doctors cannot assign appointments to other doctors via public abuse
            if (SecurityUtils.isDoctor(current)
                    && !SecurityUtils.canViewAllAppointments(current)
                    && appointment.getDoctor() != null
                    && appointment.getDoctor().getId() != null
                    && !appointment.getDoctor().getId().equals(current.getId())) {
                apiResponse.setMessage("Access denied: cannot assign appointment to another doctor.");
                return apiResponse;
            }
            appointmentRepository.save(appointment);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Appointment created successfully.");
            apiResponse.setData("appointment", hospitalMapper.toAppointmentResponse(appointment));
            apiResponse.setData("reminder", appointmentReminderService.buildReminderPayload(appointment));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse updateAppointment(AppointmentRequestDto dto) {
        return updateAppointment(toAppointmentEntity(dto));
    }

    public ApiResponse updateAppointment(Appointment appointment) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (appointment.getId() == 0) {
                apiResponse.setMessage("Appointment id is required.");
                return apiResponse;
            }
            Appointment existing = appointmentRepository.findDetailedById(appointment.getId()).orElse(null);
            if (existing == null) {
                apiResponse.setMessage("Appointment not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessAppointment(current, existing)) {
                apiResponse.setMessage("Access denied for this appointment.");
                return apiResponse;
            }
            // Patient may only update own soft fields — keep ownership
            if (SecurityUtils.isPatient(current)) {
                appointment.setRequestedBy(existing.getRequestedBy());
            } else if (appointment.getRequestedBy() != null && appointment.getRequestedBy().getId() != null) {
                User user = userRepository.findById(appointment.getRequestedBy().getId()).orElse(null);
                if (user == null || user.getRole() == null) {
                    apiResponse.setMessage("User must have a valid role and must exist.");
                    return apiResponse;
                }
                appointment.setRequestedBy(user);
            }
            if (appointment.getDoctor() != null && appointment.getDoctor().getId() == null) {
                appointment.setDoctor(null);
            } else if (appointment.getDoctor() != null && appointment.getDoctor().getId() != null) {
                userRepository.findById(appointment.getDoctor().getId())
                        .ifPresent(appointment::setDoctor);
            }
            appointment.setTenantId(existing.getTenantId());
            appointmentRepository.save(appointment);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Appointment updated successfully.");
            apiResponse.setData("appointment", hospitalMapper.toAppointmentResponse(appointment));
            apiResponse.setData("reminder", appointmentReminderService.buildReminderPayload(appointment));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    private Appointment toAppointmentEntity(AppointmentRequestDto dto) {
        Appointment a = hospitalMapper.toAppointmentEntity(dto);
        Long requestedById = dto.resolveRequestedById();
        Long doctorId = dto.resolveDoctorId();
        if (requestedById != null) {
            User u = new User();
            u.setId(requestedById);
            a.setRequestedBy(u);
        }
        if (doctorId != null) {
            User d = new User();
            d.setId(doctorId);
            a.setDoctor(d);
        }
        return a;
    }

    private String resolveTenantId(User current, String explicitTenantId) {
        if (explicitTenantId != null && !explicitTenantId.isBlank()) {
            return explicitTenantId;
        }
        if (current != null && current.getTenantId() != null && !current.getTenantId().isBlank()) {
            return current.getTenantId();
        }
        return TenantScopedEntity.DEFAULT_TENANT_ID;
    }

    public ApiResponse deleteAppointment(Long id) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            Appointment appointment = appointmentRepository.findDetailedById(id).orElse(null);
            if (appointment == null) {
                apiResponse.setMessage("Appointment not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessAppointment(current, appointment)) {
                apiResponse.setMessage("Access denied for this appointment.");
                return apiResponse;
            }
            // Only staff can delete; patients cannot wipe schedule
            if (SecurityUtils.isPatient(current)) {
                apiResponse.setMessage("Access denied: patients cannot delete appointments.");
                return apiResponse;
            }
            appointmentRepository.deleteById(id);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Appointment deleted successfully.");
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse getAppointmentsByUserId(Long userId) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            // Patients: only self. Staff with full schedule access: any. Others: deny.
            if (SecurityUtils.isPatient(current)) {
                if (!userId.equals(current.getId())) {
                    apiResponse.setMessage("Access denied for this user id.");
                    return apiResponse;
                }
            } else if (!SecurityUtils.canViewAllAppointments(current) && !SecurityUtils.isAdmin(current)) {
                apiResponse.setMessage("Access denied for this user id.");
                return apiResponse;
            }
            List<Appointment> appointments = appointmentRepository.findByRequestedById(userId);
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Appointments fetched successfully.");
            apiResponse.setData("appointments", hospitalMapper.toAppointmentResponseList(appointments));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse getAppointmentsByDoctorId(Long doctorId) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (!SecurityUtils.canQueryAsDoctorId(current, doctorId)) {
                apiResponse.setMessage("Access denied for this doctor id.");
                return apiResponse;
            }
            List<Appointment> appointments = appointmentRepository.findByDoctorId(doctorId);
            // Patients should never list by doctor id full schedule — already blocked above
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Appointments fetched successfully.");
            apiResponse.setData("appointments", hospitalMapper.toAppointmentResponseList(appointments));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse getAppointmentsByName(String name) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            List<Appointment> appointments = appointmentRepository.findByNameContaining(name == null ? "" : name);
            // Filter to what the caller may see (IDOR)
            appointments = appointments.stream()
                    .filter(a -> SecurityUtils.canAccessAppointment(current, a))
                    .collect(Collectors.toList());
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Appointments fetched successfully.");
            apiResponse.setData("appointments", hospitalMapper.toAppointmentResponseList(appointments));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    public ApiResponse getBookedTimes(Long doctorId, String date) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            java.time.LocalDate d = java.time.LocalDate.parse(date);
            java.sql.Date sqlDate = java.sql.Date.valueOf(d);
            List<Appointment> apps = appointmentRepository.findByDoctorId(doctorId);
            List<String> bookedTimes = apps.stream()
                .filter(a -> a.getDate() != null && a.getDate().toString().equals(sqlDate.toString()))
                .map(a -> a.getTime().toString())
                .map(t -> t.length() > 5 ? t.substring(0, 5) : t)
                .collect(Collectors.toList());
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Booked times fetched successfully.");
            apiResponse.setData("times", bookedTimes);
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }
}
