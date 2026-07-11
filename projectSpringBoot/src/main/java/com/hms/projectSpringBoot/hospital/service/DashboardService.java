package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.entity.Appointment;
import com.hms.projectSpringBoot.hospital.entity.Bill;
import com.hms.projectSpringBoot.hospital.entity.Medicine;
import com.hms.projectSpringBoot.hospital.entity.Prescription;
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
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

            long usersTotal = userRepository.count();
            long doctors = countRole(Role.DOCTOR);
            long patients = countRole(Role.PATIENT);
            long nurses = countRole(Role.NURSE);
            long pharmacists = countRole(Role.PHARMACIST);
            long labStaff = countRole(Role.LAB);
            long receptionists = countRole(Role.RECEPTIONIST);

            List<Appointment> allAppointments = appointmentRepository.findAll();
            List<Prescription> allPrescriptions = prescriptionRepository.findAll();
            List<Bill> billList = billRepository.findAll();
            List<Medicine> medicineList = medicineRepository.findAll();

            long appointments = allAppointments.size();
            long prescriptions = allPrescriptions.size();
            long medicines = medicineList.size();
            long reports = reportRepository.count();
            long tests = testRepository.count();
            long departments = departmentRepository.count();
            long manufacturers = manufacturerRepository.count();
            long bills = billList.size();

            long lowStock = medicineList.stream().filter(m -> m.getStock() <= LOW_STOCK_THRESHOLD).count();
            long totalStockUnits = medicineList.stream().mapToLong(Medicine::getStock).sum();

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

            List<Appointment> chartAppointments = allAppointments;
            List<Bill> chartBills = billList;
            List<Prescription> chartPrescriptions = allPrescriptions;

            if (current != null && current.getId() != null) {
                Long uid = current.getId();
                Role role = current.getRole();
                if (role == Role.DOCTOR) {
                    List<Appointment> mine = appointmentRepository.findByDoctorId(uid);
                    long myRx = prescriptionRepository.findByDoctor_Id(uid).size();
                    kpis.put("myAppointments", mine.size());
                    kpis.put("myPrescriptions", myRx);
                    chartAppointments = mine;
                    chartPrescriptions = prescriptionRepository.findByDoctor_Id(uid);
                } else if (role == Role.PATIENT) {
                    List<Appointment> mine = appointmentRepository.findByRequestedById(uid);
                    kpis.put("myAppointments", mine.size());
                    kpis.put("myBills", billRepository.findByPatientId(uid).size());
                    kpis.put("myReports", reportRepository.findByPatientId(uid).size());
                    kpis.put("myPrescriptions", prescriptionRepository.findByPatient_Id(uid).size());
                    chartAppointments = mine;
                    chartBills = billRepository.findByPatientId(uid);
                    chartPrescriptions = prescriptionRepository.findByPatient_Id(uid);
                } else if (role == Role.PHARMACIST) {
                    kpis.put("myBills", billRepository.findByPharmacistId(uid).size());
                    chartBills = billRepository.findByPharmacistId(uid);
                } else if (role == Role.RECEPTIONIST || role == Role.NURSE) {
                    kpis.put("openAppointments", appointments);
                }
            }

            // Phase C — series built only from DB entities (no mock)
            Map<String, Object> charts = buildCharts(
                    current,
                    chartAppointments,
                    chartPrescriptions,
                    chartBills,
                    medicineList,
                    doctors,
                    patients,
                    nurses,
                    pharmacists,
                    labStaff,
                    receptionists,
                    appointments,
                    prescriptions,
                    reports,
                    tests,
                    bills,
                    lowStock,
                    medicines - lowStock
            );

            response.setData("kpis", kpis);
            response.setData("charts", charts);
            response.success("Dashboard KPIs");
            return response;
        } catch (Exception e) {
            return response.error(e.getMessage());
        }
    }

    /**
     * Chart payloads for the Angular dashboard. All values come from live repositories.
     */
    private Map<String, Object> buildCharts(
            User current,
            List<Appointment> appointments,
            List<Prescription> prescriptions,
            List<Bill> bills,
            List<Medicine> medicines,
            long doctors,
            long patients,
            long nurses,
            long pharmacists,
            long labStaff,
            long receptionists,
            long appointmentsTotal,
            long prescriptionsTotal,
            long reportsTotal,
            long testsTotal,
            long billsTotal,
            long lowStock,
            long okStock
    ) {
        Map<String, Object> charts = new LinkedHashMap<>();

        // 1) RDV evolution — last 6 months (scoped to role when doctor/patient)
        charts.put("appointmentsByMonth", monthCountSeries(
                appointments.stream().map(a -> toLocalDate(a.getDate())),
                CHART_MONTHS
        ));

        // 2) Users by role (global headcount — real Role enum counts)
        Map<String, Object> usersByRole = labeledValues(
                List.of("ADMIN", "DOCTOR", "NURSE", "RECEPTIONIST", "PHARMACIST", "LAB", "PATIENT"),
                List.of(
                        countRole(Role.ADMIN),
                        doctors,
                        nurses,
                        receptionists,
                        pharmacists,
                        labStaff,
                        patients
                )
        );
        charts.put("usersByRole", usersByRole);

        // 3) Staff (non-patient) by department — real User.department links
        charts.put("staffByDepartment", staffByDepartmentSeries());

        // 4) Revenue (or patient bill totals) by month
        charts.put("revenueByMonth", monthSumSeries(
                bills.stream().map(b -> Map.entry(
                        billDate(b),
                        (long) b.getTotalAmount()
                )),
                CHART_MONTHS
        ));

        // 5) Prescriptions by month (scoped for doctor/patient)
        charts.put("prescriptionsByMonth", monthCountSeries(
                prescriptions.stream().map(p -> toLocalDate(p.getPrescriptionDate())),
                CHART_MONTHS
        ));

        // 6) Stock health for pharmacy views
        charts.put("stockHealth", labeledValues(
                List.of("OK", "LOW"),
                List.of(Math.max(0, okStock), lowStock)
        ));

        // 7) Activity snapshot — current totals (real counters)
        Role role = current != null ? current.getRole() : null;
        if (role == Role.PATIENT && current.getId() != null) {
            long myReports = reportRepository.findByPatientId(current.getId()).size();
            charts.put("activitySnapshot", labeledValues(
                    List.of("APPOINTMENTS", "PRESCRIPTIONS", "REPORTS", "BILLS"),
                    List.of((long) appointments.size(), (long) prescriptions.size(), myReports, (long) bills.size())
            ));
        } else if (role == Role.DOCTOR) {
            charts.put("activitySnapshot", labeledValues(
                    List.of("APPOINTMENTS", "PRESCRIPTIONS", "REPORTS", "TESTS"),
                    List.of((long) appointments.size(), (long) prescriptions.size(), reportsTotal, testsTotal)
            ));
        } else if (role == Role.PHARMACIST) {
            charts.put("activitySnapshot", labeledValues(
                    List.of("MEDICINES", "BILLS", "LOW_STOCK"),
                    List.of((long) medicines.size(), (long) bills.size(), lowStock)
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
        charts.put("source", "database");
        return charts;
    }

    private Map<String, Object> staffByDepartmentSeries() {
        List<User> staff = userRepository.findAll().stream()
                .filter(u -> u.getRole() != null && u.getRole() != Role.PATIENT && u.getRole() != Role.ADMIN)
                .toList();

        Map<String, Long> grouped = staff.stream()
                .collect(Collectors.groupingBy(
                        u -> u.getDepartment() != null && u.getDepartment().getDepartmentName() != null
                                ? u.getDepartment().getDepartmentName()
                                : "—",
                        LinkedHashMap::new,
                        Collectors.counting()
                ));

        // Ensure departments with zero staff still appear if they exist in DB
        departmentRepository.findAll().forEach(d -> {
            if (d.getDepartmentName() != null) {
                grouped.putIfAbsent(d.getDepartmentName(), 0L);
            }
        });

        List<String> labels = new ArrayList<>(grouped.keySet());
        List<Long> values = labels.stream().map(grouped::get).toList();
        return labeledValues(labels, values);
    }

    private Map<String, Object> monthCountSeries(Stream<LocalDate> dates, int monthsBack) {
        Map<YearMonth, Long> counts = dates
                .filter(Objects::nonNull)
                .map(YearMonth::from)
                .collect(Collectors.groupingBy(ym -> ym, Collectors.counting()));

        YearMonth end = YearMonth.now();
        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        for (int i = monthsBack - 1; i >= 0; i--) {
            YearMonth ym = end.minusMonths(i);
            labels.add(ym.toString());
            values.add(counts.getOrDefault(ym, 0L));
        }
        return labeledValues(labels, values);
    }

    private Map<String, Object> monthSumSeries(Stream<Map.Entry<LocalDate, Long>> datedAmounts, int monthsBack) {
        Map<YearMonth, Long> sums = new HashMap<>();
        datedAmounts
                .filter(e -> e.getKey() != null)
                .forEach(e -> {
                    YearMonth ym = YearMonth.from(e.getKey());
                    sums.merge(ym, e.getValue() != null ? e.getValue() : 0L, Long::sum);
                });

        YearMonth end = YearMonth.now();
        List<String> labels = new ArrayList<>();
        List<Long> values = new ArrayList<>();
        for (int i = monthsBack - 1; i >= 0; i--) {
            YearMonth ym = end.minusMonths(i);
            labels.add(ym.toString());
            values.add(sums.getOrDefault(ym, 0L));
        }
        return labeledValues(labels, values);
    }

    private Map<String, Object> labeledValues(List<String> labels, List<Long> values) {
        Map<String, Object> series = new LinkedHashMap<>();
        series.put("labels", labels);
        series.put("values", values);
        return series;
    }

    private LocalDate billDate(Bill b) {
        if (b.getInvoiceDate() != null) {
            return toLocalDate(b.getInvoiceDate());
        }
        if (b.getCreatedAt() != null) {
            return b.getCreatedAt().toLocalDate();
        }
        return null;
    }

    private LocalDate toLocalDate(java.util.Date date) {
        if (date == null) {
            return null;
        }
        if (date instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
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
