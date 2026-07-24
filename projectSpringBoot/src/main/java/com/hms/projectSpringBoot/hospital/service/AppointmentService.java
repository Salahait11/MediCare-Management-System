package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.dto.AppointmentRequestDto;
import com.hms.projectSpringBoot.hospital.dto.HospitalMapper;
import com.hms.projectSpringBoot.hospital.entity.Appointment;
import com.hms.projectSpringBoot.hospital.entity.AppointmentPriority;
import com.hms.projectSpringBoot.hospital.entity.AppointmentStatus;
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
import org.springframework.transaction.annotation.Transactional;

import com.hms.projectSpringBoot.hospital.service.AuditLogService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

    @Autowired
    private AuditLogService auditLogService;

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
            if (current == null) {
                apiResponse.setMessage("Unauthorized.");
                return apiResponse;
            }
            appointment.setTenantId(resolveTenantId(current, appointment.getTenantId()));
            // Authenticated patient cannot create RDV under another user id
            if (SecurityUtils.isPatient(current)) {
                appointment.setRequestedBy(current);
            } else if (appointment.getRequestedBy() != null && appointment.getRequestedBy().getId() != null) {
                User user = userRepository.findById(appointment.getRequestedBy().getId()).orElse(null);
                if (user != null && com.hms.projectSpringBoot.security.entity.Role.PATIENT.equals(user.getRole())) {
                    appointment.setRequestedBy(user);
                } else if (appointment.getEmail() != null && !appointment.getEmail().isBlank()) {
                    userRepository.findByEmail(appointment.getEmail()).ifPresent(p -> {
                        if (com.hms.projectSpringBoot.security.entity.Role.PATIENT.equals(p.getRole())) {
                            appointment.setRequestedBy(p);
                        }
                    });
                }
            } else if (appointment.getEmail() != null && !appointment.getEmail().isBlank()) {
                userRepository.findByEmail(appointment.getEmail()).ifPresent(p -> {
                    if (com.hms.projectSpringBoot.security.entity.Role.PATIENT.equals(p.getRole())) {
                        appointment.setRequestedBy(p);
                    }
                });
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
            // Doctors cannot assign appointments to other doctors via update either
            if (SecurityUtils.isDoctor(current)
                    && !SecurityUtils.canViewAllAppointments(current)
                    && appointment.getDoctor() != null
                    && appointment.getDoctor().getId() != null
                    && !appointment.getDoctor().getId().equals(current.getId())) {
                apiResponse.setMessage("Access denied: cannot assign appointment to another doctor.");
                return apiResponse;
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

    // ─── Status Transition ───

    @Transactional
    public ApiResponse updateStatus(Long id, AppointmentStatus newStatus, String reason) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            Appointment existing = appointmentRepository.findDetailedById(id).orElse(null);
            if (existing == null) {
                apiResponse.setMessage("Appointment not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessAppointment(current, existing)) {
                apiResponse.setMessage("Access denied for this appointment.");
                return apiResponse;
            }
            
            AppointmentStatus currentStatus = existing.getStatus();
            if (!currentStatus.canTransitionTo(newStatus)) {
                apiResponse.setMessage("Invalid status transition: " + currentStatus + " → " + newStatus);
                return apiResponse;
            }
            
            existing.setStatus(newStatus);
            
            // Track timestamps based on new status
            switch (newStatus) {
                case ARRIVED -> existing.setArrivedAt(java.time.LocalDateTime.now());
                case IN_CONSULTATION -> existing.setConsultationStartedAt(java.time.LocalDateTime.now());
                case NO_SHOW -> existing.setNoShowAt(java.time.LocalDateTime.now());
                case CANCELLED -> {
                    existing.setCancellationReason(reason);
                    existing.setCancelledBy(current != null ? current.getRole().name() : "SYSTEM");
                }
                default -> {}
            }
            
            appointmentRepository.save(existing);
            
            // Audit log
            auditLogService.logStatusChange("APPOINTMENT", existing.getId(), current, 
                currentStatus.getValue(), newStatus.getValue());
            
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Status updated to " + newStatus.getLabelFr());
            apiResponse.setData("appointment", hospitalMapper.toAppointmentResponse(existing));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    // ─── Available Doctors with Slots ───

    public ApiResponse getAvailableDoctors(Long departmentId, String dateStr, String priority) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            java.time.LocalDate date = java.time.LocalDate.parse(dateStr);
            java.sql.Date sqlDate = java.sql.Date.valueOf(date);
            
            List<User> doctors = userRepository.findByDepartmentIdAndRole(departmentId, 
                com.hms.projectSpringBoot.security.entity.Role.DOCTOR);
            
            List<Map<String, Object>> result = doctors.stream().map(doc -> {
                List<Appointment> booked = appointmentRepository.findByDoctorId(doc.getId());
                List<String> bookedTimes = booked.stream()
                    .filter(a -> a.getDate() != null && a.getDate().toString().equals(sqlDate.toString()))
                    .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED && a.getStatus() != AppointmentStatus.NO_SHOW)
                    .map(a -> a.getTime().toString().substring(0, 5))
                    .collect(Collectors.toList());
                
                List<String> allSlots = generateTimeSlots();
                List<String> available = allSlots.stream()
                    .filter(s -> !bookedTimes.contains(s))
                    .collect(Collectors.toList());
                
                Map<String, Object> docInfo = Map.of(
                    "id", doc.getId(),
                    "name", doc.getName(),
                    "availableSlots", available,
                    "slotCount", available.size()
                );
                return docInfo;
            }).filter(m -> (Integer) m.get("slotCount") > 0)
            .collect(Collectors.toList());
            
            // Sort by priority if URGENT/VERY_URGENT
            if ("URGENT".equalsIgnoreCase(priority) || "VERY_URGENT".equalsIgnoreCase(priority)) {
                result.sort((a, b) -> Integer.compare((Integer) b.get("slotCount"), (Integer) a.get("slotCount")));
            }
            
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Available doctors retrieved");
            apiResponse.setData("doctors", result);
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    private List<String> generateTimeSlots() {
        List<String> slots = new ArrayList<>();
        for (int hour = 9; hour < 12; hour++) {
            slots.add(String.format("%02d:00", hour));
            slots.add(String.format("%02d:30", hour));
        }
        for (int hour = 15; hour < 18; hour++) {
            slots.add(String.format("%02d:00", hour));
            slots.add(String.format("%02d:30", hour));
        }
        return slots;
    }

    // ─── Waiting Room ───

    public ApiResponse getWaitingRoom(Long doctorId) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            if (!SecurityUtils.canQueryAsDoctorId(current, doctorId)) {
                apiResponse.setMessage("Access denied for this doctor.");
                return apiResponse;
            }
            
            List<Appointment> waiting = appointmentRepository.findByDoctorIdAndStatusIn(doctorId, 
                List.of(AppointmentStatus.ARRIVED, AppointmentStatus.WAITING, AppointmentStatus.IN_CONSULTATION));
            
            List<Map<String, Object>> result = waiting.stream().map(a -> {
                String patientName = a.getRequestedBy() != null ? a.getRequestedBy().getName() : a.getName();
                return Map.<String, Object>of(
                    "id", a.getId(),
                    "patientName", patientName,
                    "status", a.getStatus().getValue(),
                    "statusLabel", a.getStatus().getLabelFr(),
                    "arrivedAt", a.getArrivedAt(),
                    "priority", a.getPriority().getValue(),
                    "time", a.getTime() != null ? a.getTime().toString().substring(0, 5) : null
                );
            }).sorted((a, b) -> {
                // Sort by priority (URGENT first), then by arrival time
                int p1 = AppointmentPriority.valueOf(a.get("priority").toString()).getSortOrder();
                int p2 = AppointmentPriority.valueOf(b.get("priority").toString()).getSortOrder();
                if (p1 != p2) return Integer.compare(p1, p2);
                
                java.time.LocalDateTime t1 = (java.time.LocalDateTime) a.get("arrivedAt");
                java.time.LocalDateTime t2 = (java.time.LocalDateTime) b.get("arrivedAt");
                if (t1 == null && t2 == null) return 0;
                if (t1 == null) return 1;
                if (t2 == null) return -1;
                return t1.compareTo(t2);
            }).collect(Collectors.toList());
            
            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Waiting room retrieved");
            apiResponse.setData("patients", result);
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    // ─── Rescheduling ───

    @Transactional
    public ApiResponse reschedule(Long id, String newDate, String newTime, String reason) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            Appointment existing = appointmentRepository.findDetailedById(id).orElse(null);
            if (existing == null) {
                apiResponse.setMessage("Appointment not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessAppointment(current, existing)) {
                apiResponse.setMessage("Access denied for this appointment.");
                return apiResponse;
            }

            // Only allow rescheduling for non-terminal states
            if (existing.getStatus().isTerminal()) {
                apiResponse.setMessage("Cannot reschedule a " + existing.getStatus().getValue() + " appointment.");
                return apiResponse;
            }

            java.time.LocalDate date = java.time.LocalDate.parse(newDate);
            java.time.LocalTime time = java.time.LocalTime.parse(newTime);
            java.sql.Date sqlDate = java.sql.Date.valueOf(date);
            java.sql.Time sqlTime = java.sql.Time.valueOf(time);

            // Check if new slot is available
            List<Appointment> conflicts = appointmentRepository.findByDoctorId(existing.getDoctor().getId());
            boolean slotTaken = conflicts.stream()
                .filter(a -> a.getDate() != null && a.getDate().equals(sqlDate))
                .filter(a -> a.getTime() != null && a.getTime().toString().startsWith(newTime.substring(0, 5)))
                .filter(a -> a.getId() != id)
                .filter(a -> a.getStatus() != AppointmentStatus.CANCELLED && a.getStatus() != AppointmentStatus.NO_SHOW)
                .findAny()
                .isPresent();

            if (slotTaken) {
                apiResponse.setMessage("Selected time slot is not available.");
                return apiResponse;
            }

            // Store old values for audit
            String oldDate = existing.getDate() != null ? existing.getDate().toString() : null;
            String oldTime = existing.getTime() != null ? existing.getTime().toString().substring(0, 5) : null;

            existing.setDate(sqlDate);
            existing.setTime(sqlTime);
            appointmentRepository.save(existing);

            // Audit log
            auditLogService.logAction("APPOINTMENT", existing.getId(), "RESCHEDULE", current,
                Map.of("date", oldDate, "time", oldTime),
                Map.of("date", newDate, "time", newTime),
                "Rescheduled: " + (reason != null ? reason : "No reason provided"));

            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Appointment rescheduled successfully");
            apiResponse.setData("appointment", hospitalMapper.toAppointmentResponse(existing));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }

    // ─── Cancellation with Actor Tracking ───

    @Transactional
    public ApiResponse cancel(Long id, String reason, String cancelledBy) {
        ApiResponse apiResponse = new ApiResponse(false);
        try {
            User current = SecurityUtils.currentUser();
            Appointment existing = appointmentRepository.findDetailedById(id).orElse(null);
            if (existing == null) {
                apiResponse.setMessage("Appointment not found.");
                return apiResponse;
            }
            if (!SecurityUtils.canAccessAppointment(current, existing)) {
                apiResponse.setMessage("Access denied for this appointment.");
                return apiResponse;
            }

            if (existing.getStatus().isTerminal()) {
                apiResponse.setMessage("Cannot cancel a " + existing.getStatus().getValue() + " appointment.");
                return apiResponse;
            }

            // Determine who cancelled
            String actor = cancelledBy != null ? cancelledBy : (current != null ? current.getRole().name() : "SYSTEM");
            
            existing.setStatus(AppointmentStatus.CANCELLED);
            existing.setCancellationReason(reason);
            existing.setCancelledBy(actor);
            appointmentRepository.save(existing);

            // Audit log
            auditLogService.logAction("APPOINTMENT", existing.getId(), "CANCEL", current,
                Map.of("status", existing.getStatus().getValue()),
                Map.of("status", "CANCELLED", "cancelledBy", actor, "reason", reason),
                "Cancelled by " + actor + ": " + (reason != null ? reason : "No reason provided"));

            apiResponse.setSuccessful(true);
            apiResponse.setMessage("Appointment cancelled by " + actor);
            apiResponse.setData("appointment", hospitalMapper.toAppointmentResponse(existing));
            return apiResponse;
        } catch (Exception e) {
            apiResponse.setMessage(e.getMessage());
            return apiResponse;
        }
    }
}
