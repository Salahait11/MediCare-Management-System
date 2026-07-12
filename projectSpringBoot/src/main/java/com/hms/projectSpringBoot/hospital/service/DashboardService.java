package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.repository.*;
import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.repository.UserRepository;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dashboard KPIs and chart series using SQL aggregates (COUNT/SUM/GROUP BY).
 * Does not load full entity lists into memory.
 */
@Service
public class DashboardService {

    private static final int LOW_STOCK_THRESHOLD = 10;
    private static final int CHART_MONTHS = 6;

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

            long doctors = userRepository.countByRole(Role.DOCTOR);
            long patients = userRepository.countByRole(Role.PATIENT);
            long nurses = userRepository.countByRole(Role.NURSE);
            long pharmacists = userRepository.countByRole(Role.PHARMACIST);
            long labStaff = userRepository.countByRole(Role.LAB);
            long receptionists = userRepository.countByRole(Role.RECEPTIONIST);
            long admins = userRepository.countByRole(Role.ADMIN);

            long appointments = appointmentRepository.count();
            long prescriptions = prescriptionRepository.count();
            long medicines = medicineRepository.count();
            long reports = reportRepository.count();
            long tests = testRepository.count();
            long departments = departmentRepository.count();
            long manufacturers = manufacturerRepository.count();
            long bills = billRepository.count();

            long lowStock = medicineRepository.countByStockLessThanEqual(LOW_STOCK_THRESHOLD);
            long okStock = medicineRepository.countByStockGreaterThan(LOW_STOCK_THRESHOLD);
            long totalStockUnits = medicineRepository.sumStockUnits();

            long revenueMad = billRepository.sumTotalAmount();
            long paidMad = billRepository.sumAmountPaid();
            long pendingBills = billRepository.countPendingBills();

            kpis.put("currency", "MAD");
            kpis.put("role", current != null && current.getRole() != null ? current.getRole().name() : "ANONYMOUS");
            kpis.put("userName", current != null ? current.getName() : "");
            kpis.put("userId", current != null ? current.getId() : null);

            kpis.put("usersTotal", userRepository.count());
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

            // Role-scoped counters (counts only — no entity load)
            long scopedAppointments = appointments;
            long scopedPrescriptions = prescriptions;
            long scopedBills = bills;
            long scopedReports = reports;

            List<Object[]> apptMonthRows = appointmentRepository.countByMonthSince(chartFromDate());
            List<Object[]> rxMonthRows = prescriptionRepository.countByMonthSince(chartFromDate());
            List<Object[]> revMonthRows = billRepository.sumTotalByMonthSince(chartFromDate());

            if (current != null && current.getId() != null) {
                Long uid = current.getId();
                Role role = current.getRole();
                if (role == Role.DOCTOR) {
                    scopedAppointments = appointmentRepository.countByDoctorId(uid);
                    scopedPrescriptions = prescriptionRepository.countByDoctor_Id(uid);
                    kpis.put("myAppointments", scopedAppointments);
                    kpis.put("myPrescriptions", scopedPrescriptions);
                    apptMonthRows = appointmentRepository.countByDoctorAndMonthSince(uid, chartFromDate());
                    rxMonthRows = prescriptionRepository.countByDoctorAndMonthSince(uid, chartFromDate());
                } else if (role == Role.PATIENT) {
                    scopedAppointments = appointmentRepository.countByRequestedById(uid);
                    scopedBills = billRepository.countByPatientId(uid);
                    scopedReports = reportRepository.countByPatientId(uid);
                    scopedPrescriptions = prescriptionRepository.countByPatient_Id(uid);
                    kpis.put("myAppointments", scopedAppointments);
                    kpis.put("myBills", scopedBills);
                    kpis.put("myReports", scopedReports);
                    kpis.put("myPrescriptions", scopedPrescriptions);
                    apptMonthRows = appointmentRepository.countByPatientAndMonthSince(uid, chartFromDate());
                    rxMonthRows = prescriptionRepository.countByPatientAndMonthSince(uid, chartFromDate());
                    revMonthRows = billRepository.sumTotalByPatientAndMonthSince(uid, chartFromDate());
                } else if (role == Role.PHARMACIST) {
                    scopedBills = billRepository.countByPharmacistId(uid);
                    kpis.put("myBills", scopedBills);
                    revMonthRows = billRepository.sumTotalByPharmacistAndMonthSince(uid, chartFromDate());
                } else if (role == Role.RECEPTIONIST || role == Role.NURSE) {
                    kpis.put("openAppointments", appointments);
                }
            }

            Map<String, Object> charts = buildCharts(
                    current,
                    apptMonthRows,
                    rxMonthRows,
                    revMonthRows,
                    doctors,
                    patients,
                    nurses,
                    pharmacists,
                    labStaff,
                    receptionists,
                    admins,
                    appointments,
                    prescriptions,
                    reports,
                    tests,
                    bills,
                    medicines,
                    lowStock,
                    okStock,
                    scopedAppointments,
                    scopedPrescriptions,
                    scopedBills,
                    scopedReports
            );

            response.setData("kpis", kpis);
            response.setData("charts", charts);
            response.success("Dashboard KPIs");
            return response;
        } catch (Exception e) {
            return response.error(e.getMessage());
        }
    }

    private Map<String, Object> buildCharts(
            User current,
            List<Object[]> apptMonthRows,
            List<Object[]> rxMonthRows,
            List<Object[]> revMonthRows,
            long doctors,
            long patients,
            long nurses,
            long pharmacists,
            long labStaff,
            long receptionists,
            long admins,
            long appointmentsTotal,
            long prescriptionsTotal,
            long reportsTotal,
            long testsTotal,
            long billsTotal,
            long medicinesTotal,
            long lowStock,
            long okStock,
            long scopedAppointments,
            long scopedPrescriptions,
            long scopedBills,
            long scopedReports
    ) {
        Map<String, Object> charts = new LinkedHashMap<>();

        charts.put("appointmentsByMonth", fillMonthSeries(apptMonthRows, CHART_MONTHS));
        charts.put("usersByRole", labeledValues(
                List.of("ADMIN", "DOCTOR", "NURSE", "RECEPTIONIST", "PHARMACIST", "LAB", "PATIENT"),
                List.of(admins, doctors, nurses, receptionists, pharmacists, labStaff, patients)
        ));
        charts.put("staffByDepartment", staffByDepartmentSeries());
        charts.put("revenueByMonth", fillMonthSeries(revMonthRows, CHART_MONTHS));
        charts.put("prescriptionsByMonth", fillMonthSeries(rxMonthRows, CHART_MONTHS));
        charts.put("stockHealth", labeledValues(
                List.of("OK", "LOW"),
                List.of(Math.max(0, okStock), lowStock)
        ));

        Role role = current != null ? current.getRole() : null;
        if (role == Role.PATIENT) {
            charts.put("activitySnapshot", labeledValues(
                    List.of("APPOINTMENTS", "PRESCRIPTIONS", "REPORTS", "BILLS"),
                    List.of(scopedAppointments, scopedPrescriptions, scopedReports, scopedBills)
            ));
        } else if (role == Role.DOCTOR) {
            charts.put("activitySnapshot", labeledValues(
                    List.of("APPOINTMENTS", "PRESCRIPTIONS", "REPORTS", "TESTS"),
                    List.of(scopedAppointments, scopedPrescriptions, reportsTotal, testsTotal)
            ));
        } else if (role == Role.PHARMACIST) {
            charts.put("activitySnapshot", labeledValues(
                    List.of("MEDICINES", "BILLS", "LOW_STOCK"),
                    List.of(medicinesTotal, scopedBills, lowStock)
            ));
        } else if (role == Role.LAB) {
            charts.put("activitySnapshot", labeledValues(
                    List.of("TESTS", "REPORTS", "PATIENTS", "DOCTORS"),
                    List.of(testsTotal, reportsTotal, patients, doctors)
            ));
        } else {
            charts.put("activitySnapshot", labeledValues(
                    List.of("APPOINTMENTS", "PRESCRIPTIONS", "REPORTS", "TESTS", "BILLS"),
                    List.of(appointmentsTotal, prescriptionsTotal, reportsTotal, testsTotal, billsTotal)
            ));
        }

        charts.put("monthsWindow", CHART_MONTHS);
        charts.put("source", "database-sql-aggregates");
        return charts;
    }

    private Map<String, Object> staffByDepartmentSeries() {
        List<Object[]> rows = userRepository.countStaffByDepartment();
        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        for (Object[] row : rows) {
            labels.add(row[0] != null ? String.valueOf(row[0]) : "—");
            values.add(toLong(row[1]));
        }
        return labeledValues(labels, values);
    }

    /**
     * Builds a continuous last-N-months series from SQL GROUP BY rows [ym, count/sum].
     */
    private Map<String, Object> fillMonthSeries(List<Object[]> rows, int monthsBack) {
        Map<String, Long> byYm = new HashMap<>();
        if (rows != null) {
            for (Object[] row : rows) {
                if (row == null || row.length < 2 || row[0] == null) {
                    continue;
                }
                byYm.put(String.valueOf(row[0]), toLong(row[1]));
            }
        }
        YearMonth end = YearMonth.now();
        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        for (int i = monthsBack - 1; i >= 0; i--) {
            YearMonth ym = end.minusMonths(i);
            String key = ym.toString(); // yyyy-MM matches DATE_FORMAT %Y-%m
            labels.add(key);
            values.add(byYm.getOrDefault(key, 0L));
        }
        return labeledValues(labels, values);
    }

    private Map<String, Object> labeledValues(List<String> labels, List<Long> values) {
        Map<String, Object> series = new LinkedHashMap<>();
        series.put("labels", labels);
        series.put("values", values);
        return series;
    }

    private LocalDate chartFromDate() {
        return YearMonth.now().minusMonths(CHART_MONTHS - 1L).atDay(1);
    }

    private static long toLong(Object o) {
        if (o == null) {
            return 0L;
        }
        if (o instanceof Number n) {
            return n.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(o));
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof User user)) {
            return null;
        }
        return user;
    }
}
