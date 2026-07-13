package com.hms.projectSpringBoot.security.service;

import com.hms.projectSpringBoot.hospital.entity.Appointment;
import com.hms.projectSpringBoot.hospital.entity.Bill;
import com.hms.projectSpringBoot.hospital.entity.Diagnostics;
import com.hms.projectSpringBoot.hospital.entity.Prescription;
import com.hms.projectSpringBoot.hospital.entity.Report;
import com.hms.projectSpringBoot.hospital.repository.AppointmentRepository;
import com.hms.projectSpringBoot.hospital.repository.BillRepository;
import com.hms.projectSpringBoot.hospital.repository.DiagnosticsRepository;
import com.hms.projectSpringBoot.hospital.repository.PrescriptionRepository;
import com.hms.projectSpringBoot.hospital.repository.ReportRepository;
import com.hms.projectSpringBoot.security.dto.UserMapper;
import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.repository.UserRepository;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PrivacyService {

    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final BillRepository billRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final ReportRepository reportRepository;
    private final DiagnosticsRepository diagnosticsRepository;
    private final UserMapper userMapper;

    public PrivacyService(UserRepository userRepository,
                          AppointmentRepository appointmentRepository,
                          BillRepository billRepository,
                          PrescriptionRepository prescriptionRepository,
                          ReportRepository reportRepository,
                          DiagnosticsRepository diagnosticsRepository,
                          UserMapper userMapper) {
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
        this.billRepository = billRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.reportRepository = reportRepository;
        this.diagnosticsRepository = diagnosticsRepository;
        this.userMapper = userMapper;
    }

    public ApiResponse exportCurrentUserData(User current) {
        ApiResponse response = new ApiResponse();
        if (current == null) {
            return response.error("Unauthorized");
        }

        User user = userRepository.findDetailedById(current.getId()).orElse(current);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", userMapper.toResponse(user));
        data.put("role", user.getRole() != null ? user.getRole().name() : null);
        data.put("appointments", exportAppointments(user));
        data.put("bills", exportBills(user));
        data.put("prescriptions", exportPrescriptions(user));
        data.put("reports", exportReports(user));
        data.put("diagnostics", exportDiagnostics(user));
        data.put("exportType", "personal-data");

        response.setData(data);
        response.success("Personal data exported");
        return response;
    }

    private List<Map<String, Object>> exportAppointments(User user) {
        if (user.getRole() == Role.DOCTOR) {
            return appointmentRepository.findByDoctorId(user.getId()).stream().map(this::mapAppointment).toList();
        }
        if (user.getRole() == Role.PATIENT) {
            return appointmentRepository.findByRequestedById(user.getId()).stream().map(this::mapAppointment).toList();
        }
        return List.of();
    }

    private List<Map<String, Object>> exportBills(User user) {
        if (user.getRole() == Role.DOCTOR) {
            return billRepository.findByDoctorId(user.getId()).stream().map(this::mapBill).toList();
        }
        if (user.getRole() == Role.PATIENT) {
            return billRepository.findByPatientId(user.getId()).stream().map(this::mapBill).toList();
        }
        return List.of();
    }

    private List<Map<String, Object>> exportPrescriptions(User user) {
        if (user.getRole() == Role.DOCTOR) {
            return prescriptionRepository.findByDoctor_Id(user.getId()).stream().map(this::mapPrescription).toList();
        }
        if (user.getRole() == Role.PATIENT) {
            return prescriptionRepository.findByPatient_Id(user.getId()).stream().map(this::mapPrescription).toList();
        }
        return List.of();
    }

    private List<Map<String, Object>> exportReports(User user) {
        if (user.getRole() == Role.LAB || user.getRole() == Role.DOCTOR) {
            return reportRepository.findAll().stream().map(this::mapReport).toList();
        }
        if (user.getRole() == Role.PATIENT) {
            return reportRepository.findByPatientId(user.getId()).stream().map(this::mapReport).toList();
        }
        return List.of();
    }

    private List<Map<String, Object>> exportDiagnostics(User user) {
        if (user.getRole() == Role.DOCTOR) {
            return diagnosticsRepository.findByDoctorId(user.getId()).stream().map(this::mapDiagnostics).toList();
        }
        if (user.getRole() == Role.PATIENT) {
            return diagnosticsRepository.findByPatientId(user.getId()).stream().map(this::mapDiagnostics).toList();
        }
        return List.of();
    }

    private Map<String, Object> mapAppointment(Appointment appointment) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", appointment.getId());
        map.put("name", appointment.getName());
        map.put("email", appointment.getEmail());
        map.put("date", appointment.getDate());
        map.put("time", appointment.getTime());
        map.put("notes", appointment.getNotes());
        return map;
    }

    private Map<String, Object> mapBill(Bill bill) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", bill.getId());
        map.put("totalAmount", bill.getTotalAmount());
        map.put("amountPaid", bill.getAmountPaid());
        map.put("status", bill.getStatus());
        return map;
    }

    private Map<String, Object> mapPrescription(Prescription prescription) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", prescription.getId());
        map.put("notes", prescription.getNotes());
        map.put("prescriptionDate", prescription.getPrescriptionDate());
        return map;
    }

    private Map<String, Object> mapReport(Report report) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", report.getId());
        map.put("reportName", report.getReportName());
        map.put("description", report.getDescription());
        map.put("createdAt", report.getCreatedAt());
        map.put("testDate", report.getTestDate());
        return map;
    }

    private Map<String, Object> mapDiagnostics(Diagnostics diagnostics) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", diagnostics.getId());
        map.put("testDate", diagnostics.getTestDate());
        map.put("testResult", diagnostics.getTestResult());
        map.put("price", diagnostics.getPrice());
        return map;
    }
}