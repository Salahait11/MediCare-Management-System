package com.hms.projectSpringBoot.hospital.controller;

import com.hms.projectSpringBoot.hospital.dto.AppointmentRequestDto;
import com.hms.projectSpringBoot.hospital.service.AppointmentService;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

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
}
