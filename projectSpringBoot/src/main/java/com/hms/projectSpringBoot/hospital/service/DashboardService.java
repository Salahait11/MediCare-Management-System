package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.entity.Bill;
import com.hms.projectSpringBoot.hospital.entity.Medicine;
import com.hms.projectSpringBoot.hospital.repository.*;
import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.repository.UserRepository;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private static final int LOW_STOCK_THRESHOLD = 10;

    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final MedicineRepository medicineRepository;
    private final BillRepository billRepository;
    private final ReportRepository reportRepository;
    private final TestRepository testRepository;
    private final DepartmentRepository departmentRepository;
    private final ManufacturerRepository manufacturerRepository;

    public DashboardService(
            UserRepository userRepository,
            AppointmentRepository appointmentRepository,
            PrescriptionRepository prescriptionRepository,
            MedicineRepository medicineRepository,
            BillRepository billRepository,
            ReportRepository reportRepository,
            TestRepository testRepository,
            DepartmentRepository departmentRepository,
            ManufacturerRepository manufacturerRepository) {
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.medicineRepository = medicineRepository;
        this.billRepository = billRepository;
        this.reportRepository = reportRepository;
        this.testRepository = testRepository;
        this.departmentRepository = departmentRepository;
        this.manufacturerRepository = manufacturerRepository;
    }

    public ApiResponse getKpis() {
        ApiResponse response = new ApiResponse();
        try {
            User current = currentUser();
            Map<String, Object> kpis = new HashMap<>();

            long usersTotal = userRepository.count();
            long doctors = countRole(Role.DOCTOR);
            long patients = countRole(Role.PATIENT);
            long nurses = countRole(Role.NURSE);
            long pharmacists = countRole(Role.PHARMACIST);
            long labStaff = countRole(Role.LAB);
            long receptionists = countRole(Role.RECEPTIONIST);

            long appointments = appointmentRepository.count();
            long prescriptions = prescriptionRepository.count();
            long medicines = medicineRepository.count();
            long reports = reportRepository.count();
            long tests = testRepository.count();
            long departments = departmentRepository.count();
            long manufacturers = manufacturerRepository.count();
            long bills = billRepository.count();

            List<Medicine> medicineList = medicineRepository.findAll();
            long lowStock = medicineList.stream().filter(m -> m.getStock() <= LOW_STOCK_THRESHOLD).count();
            long totalStockUnits = medicineList.stream().mapToLong(Medicine::getStock).sum();

            List<Bill> billList = billRepository.findAll();
            long revenueMad = billList.stream().mapToLong(Bill::getTotalAmount).sum();
            long paidMad = billList.stream().mapToLong(Bill::getAmountPaid).sum();
            long pendingBills = billList.stream()
                    .filter(b -> b.getStatus() != null && !"Paid".equalsIgnoreCase(b.getStatus()))
                    .count();

            kpis.put("currency", "MAD");
            kpis.put("role", current != null && current.getRole() != null ? current.getRole().name() : "ANONYMOUS");
            kpis.put("userName", current != null ? current.getName() : "");
            kpis.put("userId", current != null ? current.getId() : null);

            kpis.put("usersTotal", usersTotal);
            kpis.put("doctors", doctors);
            kpis.put("patients", patients);
            kpis.put("nurses", nurses);
            kpis.put("pharmacists", pharmacists);
            kpis.put("labStaff", labStaff);
            kpis.put("receptionists", receptionists);

            kpis.put("appointments", appointments);
            kpis.put("prescriptions", prescriptions);
            kpis.put("medicines", medicines);
            kpis.put("lowStock", lowStock);
            kpis.put("lowStockThreshold", LOW_STOCK_THRESHOLD);
            kpis.put("totalStockUnits", totalStockUnits);
            kpis.put("reports", reports);
            kpis.put("tests", tests);
            kpis.put("departments", departments);
            kpis.put("manufacturers", manufacturers);
            kpis.put("bills", bills);
            kpis.put("revenueMad", revenueMad);
            kpis.put("paidMad", paidMad);
            kpis.put("pendingBills", pendingBills);

            if (current != null && current.getId() != null) {
                Long uid = current.getId();
                Role role = current.getRole();
                if (role == Role.DOCTOR) {
                    kpis.put("myAppointments", appointmentRepository.findByDoctorId(uid).size());
                    kpis.put("myPrescriptions", prescriptionRepository.findByDoctor_Id(uid).size());
                } else if (role == Role.PATIENT) {
                    kpis.put("myAppointments", appointmentRepository.findByRequestedById(uid).size());
                    kpis.put("myBills", billRepository.findByPatientId(uid).size());
                    kpis.put("myReports", reportRepository.findByPatientId(uid).size());
                    kpis.put("myPrescriptions", prescriptionRepository.findByPatient_Id(uid).size());
                } else if (role == Role.PHARMACIST) {
                    kpis.put("myBills", billRepository.findByPharmacistId(uid).size());
                } else if (role == Role.RECEPTIONIST || role == Role.NURSE) {
                    kpis.put("openAppointments", appointments);
                }
            }

            response.setData("kpis", kpis);
            response.success("Dashboard KPIs");
            return response;
        } catch (Exception e) {
            return response.error(e.getMessage());
        }
    }

    private long countRole(Role role) {
        return userRepository.findAllByRole(role)
                .map(List::size)
                .orElse(0);
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof User user)) {
            return null;
        }
        return user;
    }
}
