package com.hms.projectSpringBoot.hospital.controller;

import com.hms.projectSpringBoot.hospital.dto.AppointmentRequestDto;
import com.hms.projectSpringBoot.hospital.entity.AppointmentStatus;
import com.hms.projectSpringBoot.hospital.service.AppointmentService;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.repository.UserRepository;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/")
    public ApiResponse getAllAppointments(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return appointmentService.getAllAppointments(page, size);
    }

    @GetMapping("/{id}")
    public ApiResponse getAppointmentById(@PathVariable Long id) {
        return appointmentService.getAppointmentById(id);
    }

    @PostMapping("/save")
    public ApiResponse createAppointment(@RequestBody AppointmentRequestDto appointment) {
        return appointmentService.createAppointment(appointment);
    }

    @PutMapping("/update")
    public ApiResponse updateAppointment(@RequestBody AppointmentRequestDto appointment) {
        return appointmentService.updateAppointment(appointment);
    }

    @DeleteMapping("/{id}")
    public ApiResponse deleteAppointment(@PathVariable Long id) {
        return appointmentService.deleteAppointment(id);
    }

    @GetMapping("/{id}/reminder")
    public ApiResponse getReminder(@PathVariable Long id) {
        return appointmentService.getReminderById(id);
    }

    @GetMapping("/getAppointmentsByUserId")
    public ApiResponse getAppointmentsByUserId(@RequestParam Long userId) {
        return appointmentService.getAppointmentsByUserId(userId);
    }

    @GetMapping("/getAppointmentsByDoctorId")
    public ApiResponse getAppointmentsByDoctorId(@RequestParam Long doctorId) {
        return appointmentService.getAppointmentsByDoctorId(doctorId);
    }

    @GetMapping("/searchByName")
    public ApiResponse getAppointmentsByName(@RequestParam String name) {
        return appointmentService.getAppointmentsByName(name);
    }

    @GetMapping("/booked-times")
    public ApiResponse getBookedTimes(@RequestParam Long doctorId, @RequestParam String date) {
        return appointmentService.getBookedTimes(doctorId, date);
    }

    // ─── Waiting Room Workflow Endpoints ───

    /**
     * Patient arrives: CONFIRMED → ARRIVED
     */
    @PostMapping("/{id}/arrive")
    public ApiResponse markArrived(@PathVariable Long id) {
        return appointmentService.updateStatus(id, AppointmentStatus.ARRIVED, "Patient checked in");
    }

    /**
     * Move to waiting room: ARRIVED → WAITING
     */
    @PostMapping("/{id}/wait")
    public ApiResponse markWaiting(@PathVariable Long id) {
        return appointmentService.updateStatus(id, AppointmentStatus.WAITING, "Patient in waiting room");
    }

    /**
     * Start consultation: WAITING → IN_CONSULTATION
     */
    @PostMapping("/{id}/consult")
    public ApiResponse startConsultation(@PathVariable Long id) {
        return appointmentService.updateStatus(id, AppointmentStatus.IN_CONSULTATION, "Consultation started");
    }

    /**
     * Complete consultation: IN_CONSULTATION → COMPLETED
     */
    @PostMapping("/{id}/complete")
    public ApiResponse completeConsultation(@PathVariable Long id) {
        return appointmentService.updateStatus(id, AppointmentStatus.COMPLETED, "Consultation completed");
    }

    /**
     * Mark as no-show: LATE → NO_SHOW (or CONFIRMED → NO_SHOW)
     */
    @PostMapping("/{id}/no-show")
    public ApiResponse markNoShow(@PathVariable Long id, @RequestParam(required = false) String reason) {
        return appointmentService.updateStatus(id, AppointmentStatus.NO_SHOW, reason != null ? reason : "Patient did not arrive");
    }

    /**
     * Cancel appointment with actor tracking and reason
     */
    @PostMapping("/{id}/cancel")
    public ApiResponse cancelAppointment(@PathVariable Long id, @RequestBody(required = false) Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        return appointmentService.updateStatus(id, AppointmentStatus.CANCELLED, reason != null ? reason : "Cancelled");
    }

    /**
     * Reschedule appointment to new date/time
     */
    @PostMapping("/{id}/reschedule")
    public ApiResponse rescheduleAppointment(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        String newDateStr = (String) body.get("newDate");
        String newTimeStr = (String) body.get("newTime");
        String reason = (String) body.get("reason");
        return appointmentService.reschedule(id, newDateStr, newTimeStr, reason);
    }

    /**
     * Get available doctors for a department with their available time slots
     */
    @GetMapping("/available-doctors")
    public ApiResponse getAvailableDoctors(
            @RequestParam Long departmentId,
            @RequestParam String date,
            @RequestParam(required = false) String priority) {
        return appointmentService.getAvailableDoctors(departmentId, date, priority);
    }

    /**
     * Get waiting room list for a doctor (WAITING + IN_CONSULTATION)
     */
    @GetMapping("/waiting-room/{doctorId}")
    public ApiResponse getWaitingRoom(@PathVariable Long doctorId) {
        return appointmentService.getWaitingRoom(doctorId);
    }
}