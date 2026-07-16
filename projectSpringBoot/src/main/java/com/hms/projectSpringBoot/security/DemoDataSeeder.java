package com.hms.projectSpringBoot.security;

import com.hms.projectSpringBoot.hospital.entity.*;
import com.hms.projectSpringBoot.hospital.repository.*;
import com.hms.projectSpringBoot.security.entity.*;
import com.hms.projectSpringBoot.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "security.seed.enabled", havingValue = "true")
@Order(2)
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);
    private static final String DOMAIN = "clinique-atlas.ma";
    private static final String[] CITIES = {"Casablanca", "Rabat", "Marrakech", "Fès", "Tanger", "Agadir", "Meknès", "Oujda"};
    private static final String[] STREETS = {"Bd Mohammed V", "Av. Hassan II", "Rue Ibn Sina", "Bd Zerktouni", "Av. des FAR", "Rue Oued El Makhazine"};
    private static final String[] GENDERS = {"Homme", "Femme"};
    private static final String[] CIN_PREFIXES = {"AB", "CD", "EF", "GH", "JK", "LM", "NP", "RS", "TU", "VW", "XY", "BZ", "CK", "DT", "FM", "GN", "HR", "JL", "KN", "PV"};

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final ManufacturerRepository manufacturerRepository;
    private final MedicineRepository medicineRepository;
    private final MedicineLotRepository medicineLotRepository;
    private final AppointmentRepository appointmentRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final TestRepository testRepository;
    private final DiagnosticsRepository diagnosticsRepository;
    private final BillRepository billRepository;
    private final BillPaymentRepository billPaymentRepository;
    private final ReportRepository reportRepository;
    private final NotificationRepository notificationRepository;
    private final ClinicFiscalProfileRepository clinicFiscalProfileRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${security.demo-password:}")
    private String demoPassword;

    private String encodedPassword;
    private final Random rnd = new Random(42);

    // IDs of created entities for cross-referencing
    private final List<User> doctors = new ArrayList<>();
    private final List<User> patients = new ArrayList<>();
    private final List<User> staff = new ArrayList<>();
    private final List<Medicine> medicines = new ArrayList<>();
    private final List<Manufacturer> manufacturers = new ArrayList<>();
    private final Department cardioDept = new Department();
    private final Department neuroDept = new Department();
    private final Department pedDept = new Department();
    private final Department surgDept = new Department();
    private final Department orthoDept = new Department();
    private final Department urgentDept = new Department();
    private final Department labDept = new Department();
    private final Department pharmaDept = new Department();

    @Override
    public void run(String... args) {
        if (demoPassword == null || demoPassword.isBlank() || demoPassword.length() < 8) {
            log.warn("DemoDataSeeder: DEMO_PASSWORD not properly configured, skipping");
            return;
        }
        if (manufacturerRepository.count() > 0) {
            log.info("Demo data already present, skipping DemoDataSeeder");
            return;
        }
        encodedPassword = passwordEncoder.encode(demoPassword);

        seedManufacturersAndMedicines();
        seedMedicineLots();
        seedMoreUsers();
        seedAppointments();
        seedPrescriptions();
        seedLabTests();
        seedDiagnostics();
        seedReports();
        seedBillsAndPayments();
        seedNotifications();

        log.info("DemoDataSeeder completed: {} manufacturers, {} medicines, {} users, {} appointments, {} prescriptions, {} tests, {} bills",
                manufacturers.size(), medicines.size(),
                userRepository.count(), appointmentRepository.count(),
                prescriptionRepository.count(), testRepository.count(),
                billRepository.count());
    }

    private void seedManufacturersAndMedicines() {
        List<Object[]> manuData = Arrays.asList(
                new Object[]{"Sothema", "Bd de la Grande Ceinture, Casablanca", "+212 522 350 350", "contact@sothema.ma"},
                new Object[]{"Cooper Pharma", "Av. Hassan II, Mohammedia", "+212 523 320 200", "info@cooperpharma.ma"},
                new Object[]{"Sanofi Maroc", "Quartier Californie, Casablanca", "+212 522 490 000", "contact@sanofi.ma"},
                new Object[]{"Pfizer Maroc", "Bd Al Qods, Casablanca", "+212 522 480 000", "info@pfizer.ma"},
                new Object[]{"GSK Maroc", "Bd Abdelmoumen, Casablanca", "+212 522 540 000", "contact@gsk.ma"},
                new Object[]{"Novartis Maroc", "Av. Annakhil, Rabat", "+212 537 710 000", "info@novartis.ma"},
                new Object[]{"Bayer Maroc", "Bd Moulay Youssef, Casablanca", "+212 522 430 000", "contact@bayer.ma"},
                new Object[]{"AstraZeneca Maroc", "Quartier Racine, Casablanca", "+212 522 590 000", "info@astrazeneca.ma"}
        );
        for (Object[] m : manuData) {
            Manufacturer man = new Manufacturer();
            man.setManufacturerName((String) m[0]);
            man.setAddress((String) m[1]);
            man.setContactNumber((String) m[2]);
            man.setEmail((String) m[3]);
            man.setCreatedAt(LocalDateTime.now());
            man.setUpdatedAt(LocalDateTime.now());
            manufacturerRepository.save(man);
            manufacturers.add(man);
        }

        List<Object[]> medData = Arrays.asList(
                new Object[]{0, "Doliprane 1000mg", "Comprimé", "Prendre 1 comprimé 3x/jour", "1000 mg", 25, 200, 15, "2027-08-15", 120},
                new Object[]{0, "Dafalgan 500mg", "Gélule", "1 gélule 2x/jour", "500 mg", 18, 300, 12, "2027-06-20", 90},
                new Object[]{1, "Augmentin 1g", "Comprimé", "1 comprimé 2x/jour", "1 g", 45, 150, 35, "2027-04-10", 220},
                new Object[]{1, "Amoxicilline 500mg", "Gélule", "1 gélule 3x/jour", "500 mg", 35, 250, 25, "2027-05-15", 160},
                new Object[]{2, "Doliprane 500mg Enfant", "Sirop", "5 ml 3x/jour", "500 mg/5ml", 30, 80, 20, "2027-03-01", 150},
                new Object[]{2, "Ventoline 100µg", "Aérosol", "1 bouffée si besoin", "100 µg", 55, 60, 40, "2027-02-28", 280},
                new Object[]{3, "Lipitor 20mg", "Comprimé", "1 comprimé/jour", "20 mg", 120, 100, 80, "2027-09-30", 90},
                new Object[]{3, "Norvasc 5mg", "Comprimé", "1 comprimé/jour", "5 mg", 80, 120, 60, "2027-07-15", 65},
                new Object[]{0, "Ibuprofène 400mg", "Comprimé", "1 comprimé 2x/jour", "400 mg", 20, 180, 14, "2027-10-01", 95},
                new Object[]{4, "Seretide 250µg", "Aérosol", "2 bouffées 2x/jour", "250 µg", 180, 40, 130, "2026-12-15", 350},
                new Object[]{4, "Augmentin 500mg", "Suspension", "5 ml 2x/jour", "500 mg/5ml", 40, 90, 28, "2027-04-20", 200},
                new Object[]{5, "Exforge 10mg", "Comprimé", "1 comprimé/jour", "10 mg", 95, 70, 65, "2027-08-01", 75},
                new Object[]{5, "Glucophage 850mg", "Comprimé", "1 comprimé 2x/jour", "850 mg", 45, 140, 30, "2027-06-10", 110},
                new Object[]{6, "Aspirine 100mg", "Comprimé", "1 comprimé/jour", "100 mg", 10, 500, 6, "2028-01-20", 18},
                new Object[]{6, "Lasilix 40mg", "Comprimé", "1 comprimé/jour", "40 mg", 30, 100, 22, "2027-05-30", 48},
                new Object[]{7, "Nexium 20mg", "Comprimé", "1 comprimé/jour", "20 mg", 75, 90, 55, "2027-09-15", 140},
                new Object[]{4, "Zantac 150mg", "Comprimé", "1 comprimé 2x/jour", "150 mg", 50, 85, 38, "2027-07-20", 110},
                new Object[]{2, "Rhinureflex 8mg", "Comprimé", "1 comprimé 3x/jour", "8 mg", 22, 200, 16, "2027-11-01", 45},
                new Object[]{1, "Plaquenil 200mg", "Comprimé", "1 comprimé/jour", "200 mg", 95, 60, 70, "2027-04-05", 200},
                new Object[]{3, "Celebrex 200mg", "Gélule", "1 gélule/jour", "200 mg", 110, 75, 85, "2027-08-20", 180},
                new Object[]{7, "Crestor 10mg", "Comprimé", "1 comprimé/jour", "10 mg", 140, 55, 100, "2027-10-10", 260},
                new Object[]{0, "Voltarene 50mg", "Comprimé", "1 comprimé 2x/jour", "50 mg", 28, 160, 18, "2027-06-25", 70},
                new Object[]{6, "Dafalgan 1g Effervescent", "Comprimé eff.", "1 comprimé 3x/jour", "1 g", 22, 220, 15, "2027-05-10", 95},
                new Object[]{5, "Humalog 100UI/ml", "Injectable", "Selon prescription", "100 UI/ml", 250, 30, 200, "2026-11-30", 480},
                new Object[]{2, "Atarax 25mg", "Comprimé", "1 comprimé 2x/jour", "25 mg", 35, 95, 25, "2027-09-01", 65},
                new Object[]{3, "Dépakine 500mg", "Comprimé", "1 comprimé 2x/jour", "500 mg", 85, 50, 60, "2027-03-15", 170},
                new Object[]{1, "Forxiga 10mg", "Comprimé", "1 comprimé/jour", "10 mg", 160, 45, 120, "2027-07-01", 300},
                new Object[]{7, "Jardiance 25mg", "Comprimé", "1 comprimé/jour", "25 mg", 170, 40, 130, "2027-08-10", 320},
                new Object[]{4, "Xarelto 20mg", "Comprimé", "1 comprimé/jour", "20 mg", 200, 35, 155, "2027-04-25", 380},
                new Object[]{5, "Synthroid 100µg", "Comprimé", "1 comprimé/jour", "100 µg", 60, 110, 45, "2027-12-01", 100}
        );

        for (Object[] md : medData) {
            Medicine med = new Medicine();
            med.setManufacturer(manufacturers.get((int) md[0]));
            med.setMedicineName((String) md[1]);
            med.setDosageForm((String) md[2]);
            med.setInstructions((String) md[3]);
            med.setMedicineStrength((String) md[4]);
            med.setPrice((int) md[5]);
            med.setStock((int) md[6]);
            med.setMinStockThreshold((int) md[7]);
            med.setExpiryDate(LocalDate.parse((String) md[8]));
            med.setPurchasePrice((int) md[9]);
            med.setLotNumber("LOT-" + (medicines.size() + 1));
            med.setSupplierName((String) ((Object[]) manuData.get((int) md[0]))[0]);
            med.setCreatedAt(LocalDateTime.now());
            med.setUpdatedAt(LocalDateTime.now());
            medicineRepository.save(med);
            medicines.add(med);
        }
        log.info("Seeded {} manufacturers and {} medicines", manufacturers.size(), medicines.size());
    }

    private void seedMedicineLots() {
        String[] suppliers = {"Sothema", "Cooper Pharma", "Sanofi Maroc", "Pfizer Maroc", "GSK Maroc"};
        for (int i = 0; i < medicines.size(); i++) {
            Medicine med = medicines.get(i);
            int numLots = 1 + rnd.nextInt(2);
            for (int j = 0; j < numLots; j++) {
                MedicineLot lot = new MedicineLot();
                lot.setMedicine(med);
                lot.setLotNumber("LOT-" + med.getMedicineName().substring(0, 3).toUpperCase() + "-" + (j + 1));
                lot.setExpiryDate(med.getExpiryDate());
                int qty = 20 + rnd.nextInt(80);
                lot.setQuantityReceived(qty);
                lot.setQuantityRemaining(Math.max(0, qty - rnd.nextInt(qty / 2)));
                lot.setPurchasePrice(med.getPurchasePrice());
                lot.setSellingPrice(med.getPrice());
                lot.setSupplierName(suppliers[rnd.nextInt(suppliers.length)]);
                lot.setSupplierRef("CMD-" + (1000 + rnd.nextInt(9000)));
                lot.setReceivedDate(LocalDate.now().minusDays(rnd.nextInt(120)));
                lot.setCreatedAt(LocalDateTime.now());
                lot.setUpdatedAt(LocalDateTime.now());
                medicineLotRepository.save(lot);
            }
        }
        log.info("Seeded medicine lots");
    }

    private void seedMoreUsers() {
        if (!loadDepartments()) return;

        List<String[]> extraDoctors = Arrays.asList(
                new String[]{"Dr. Imane El Khoury", "dr.khoury@" + DOMAIN, "Pédiatrie", "Pédiatre",
                        "MD, DES Pédiatrie (Université Hassan II)", "+212 661-300-400"},
                new String[]{"Dr. Reda Mansouri", "dr.mansouri@" + DOMAIN, "Chirurgie générale", "Chirurgien",
                        "MD, DES Chirurgie Générale (Université Mohammed V)", "+212 662-400-500"},
                new String[]{"Dr. Noura Idrissi", "dr.nidrissi@" + DOMAIN, "Orthopédie", "Orthopédiste",
                        "MD, DES Orthopédie (Université Cadi Ayyad)", "+212 663-500-600"},
                new String[]{"Dr. Samir Benjelloun", "dr.benjelloun@" + DOMAIN, "Urgences", "Médecin Urgentiste",
                        "MD, DES Médecine d'Urgence (Université Ibn Tofail)", "+212 664-600-700"},
                new String[]{"Dr. Meryem Fassi", "dr.fassi@" + DOMAIN, "Cardiologie", "Cardiologue",
                        "MD, DES Cardiologie (Université Sidi Mohamed Ben Abdellah)", "+212 665-700-800"}
        );
        Map<String, Department> deptMap = new HashMap<>();
        deptMap.put("Cardiologie", cardioDept);
        deptMap.put("Neurologie", neuroDept);
        deptMap.put("Pédiatrie", pedDept);
        deptMap.put("Chirurgie générale", surgDept);
        deptMap.put("Orthopédie", orthoDept);
        deptMap.put("Urgences", urgentDept);

        for (String[] d : extraDoctors) {
            User doc = createUser(d[0], d[1], Role.DOCTOR, d[5], "Homme",
                    35 + rnd.nextInt(20), CasablancaAddress(), "fr");
            doc.setDepartment(deptMap.get(d[2]));
            doc.setDoctorProfile(DoctorProfile.of(doc, d[4], d[3], null));
            userRepository.save(doc);
            doctors.add(doc);
        }

        List<String[]> extraStaff = Arrays.asList(
                new String[]{"Ahmed Benjelloun", "pharma2@" + DOMAIN, Role.PHARMACIST.name(), "Pharmacien", "+212 666-800-900"},
                new String[]{"Samira Fassi", "infirmiere2@" + DOMAIN, Role.NURSE.name(), "Infirmière en Chef", "+212 667-900-100"},
                new String[]{"Yasmine Alami", "reception2@" + DOMAIN, Role.RECEPTIONIST.name(), "Réceptionniste", "+212 668-100-200"},
                new String[]{"Khalid Ouazzani", "labo2@" + DOMAIN, Role.LAB.name(), "Technicien de Laboratoire", "+212 669-200-300"},
                new String[]{"Fatiha Rouissi", "infirmiere3@" + DOMAIN, Role.NURSE.name(), "Infirmière Urgences", "+212 670-300-400"}
        );
        for (String[] s : extraStaff) {
            User u = createUser(s[0], s[1], Role.valueOf(s[2]), s[4], rnd.nextBoolean() ? "Homme" : "Femme",
                    25 + rnd.nextInt(15), CasablancaAddress(), "fr");
            if (u.getRole() == Role.PHARMACIST) u.setDepartment(pharmaDept);
            if (u.getRole() == Role.NURSE) u.setDepartment(urgentDept);
            if (u.getRole() == Role.LAB) u.setDepartment(labDept);
            if (u.getRole() == Role.NURSE && s[0].contains("Rouissi")) u.setDepartment(urgentDept);
            userRepository.save(u);
            staff.add(u);
        }

        String[][] patientData = {
                {"Fatima Benali", "ft.benali@" + DOMAIN, "Femme", "Casablanca, Hay Mohammadi", "fr"},
                {"Mohamed Alaoui", "mhd.alaoui@" + DOMAIN, "Homme", "Casablanca, Bourgogne", "fr"},
                {"Amina Bouziane", "amina.bouziane@" + DOMAIN, "Femme", "Rabat, Agdal", "fr"},
                {"Hassan El Fassi", "h.elfassi@" + DOMAIN, "Homme", "Casablanca, Ain Sebaa", "fr"},
                {"Latifa Mansouri", "l.mansouri@" + DOMAIN, "Femme", "Casablanca, Maârif", "fr"},
                {"Said Oulhaj", "said.oulhaj@" + DOMAIN, "Homme", "Fès, Ville Nouvelle", "fr"},
                {"Khadija Bennis", "k.bennis@" + DOMAIN, "Femme", "Tanger, centre", "fr"},
                {"Brahim Bennani", "b.bennani@" + DOMAIN, "Homme", "Marrakech, Guéliz", "fr"},
                {"Zineb El Amrani", "z.elamrani@" + DOMAIN, "Femme", "Casablanca, Californie", "fr"},
                {"Rachid Ouahabi", "r.ouahabi@" + DOMAIN, "Homme", "Rabat, Hay Riad", "fr"},
                {"Meryem Sakhi", "m.sakhi@" + DOMAIN, "Femme", "Casablanca, Anfa", "fr"},
                {"Nabil Rafiq", "n.rafiq@" + DOMAIN, "Homme", "Casablanca, Derb Ghalef", "fr"},
                {"Souad Lamrani", "s.lamrani@" + DOMAIN, "Femme", "Agadir, Founty", "fr"},
                {"Driss Benjelloun", "d.benjelloun@" + DOMAIN, "Homme", "Oujda, centre", "fr"},
                {"Hafsa Kabbaj", "h.kabbaj@" + DOMAIN, "Femme", "Casablanca, Racine", "fr"},
                {"Farid Bakkali", "f.bakkali@" + DOMAIN, "Homme", "Casablanca, Sidi Maârouf", "fr"},
                {"Selma Aït Ali", "s.aitali@" + DOMAIN, "Femme", "Rabat, Souissi", "en"},
                {"Fouad Belmahi", "f.belmahi@" + DOMAIN, "Homme", "Casablanca, Beauséjour", "fr"},
                {"Malika Rifi", "m.rifi@" + DOMAIN, "Femme", "Fès, Atlas", "fr"},
                {"Adil Fakhri", "a.fakhri@" + DOMAIN, "Homme", "Casablanca, Hôpital", "fr"},
                {"Naima Touzani", "n.touzani@" + DOMAIN, "Femme", "Casablanca, Palmiers", "fr"},
                {"Younes El Bakkali", "y.elbakkali@" + DOMAIN, "Homme", "Tanger, Boukhalef", "fr"},
                {"Laila Berrada", "l.berrada@" + DOMAIN, "Femme", "Rabat, Orangers", "fr"},
                {"Mustapha Ghazi", "m.ghazi@" + DOMAIN, "Homme", "Casablanca, Oasis", "fr"},
                {"Hayat El Khayat", "h.elkhayat@" + DOMAIN, "Femme", "Marrakech, Hivernage", "fr"},
                {"Rachida Bennis", "rachida.bennis@" + DOMAIN, "Femme", "Casablanca, Val d'Anfa", "fr"}
        };
        for (String[] p : patientData) {
            int age = 18 + rnd.nextInt(60);
            String cin = CIN_PREFIXES[rnd.nextInt(CIN_PREFIXES.length)] + String.format("%06d", rnd.nextInt(999999));
            String amo = "AMO-" + (2026 - (age / 10)) + "-" + String.format("%04d", rnd.nextInt(9999));
            User pat = createUser(p[0], p[1], Role.PATIENT, null, p[2], age, p[3], p[4]);
            pat.setPatientProfile(PatientProfile.of(pat, cin, amo));
            userRepository.save(pat);
            patients.add(pat);
        }
        log.info("Seeded {} additional patients (total: {})", patientData.length, patients.size());
    }

    private boolean loadDepartments() {
        try {
            cardioDept.setId(departmentRepository.findByDepartmentName("Cardiologie").getId());
            cardioDept.setDepartmentName("Cardiologie");
            neuroDept.setId(departmentRepository.findByDepartmentName("Neurologie").getId());
            neuroDept.setDepartmentName("Neurologie");
            pedDept.setId(departmentRepository.findByDepartmentName("Pédiatrie").getId());
            pedDept.setDepartmentName("Pédiatrie");
            surgDept.setId(departmentRepository.findByDepartmentName("Chirurgie générale").getId());
            surgDept.setDepartmentName("Chirurgie générale");
            orthoDept.setId(departmentRepository.findByDepartmentName("Orthopédie").getId());
            orthoDept.setDepartmentName("Orthopédie");
            urgentDept.setId(departmentRepository.findByDepartmentName("Urgences").getId());
            urgentDept.setDepartmentName("Urgences");
            labDept.setId(departmentRepository.findByDepartmentName("Laboratoire").getId());
            labDept.setDepartmentName("Laboratoire");
            pharmaDept.setId(departmentRepository.findByDepartmentName("Pharmacie").getId());
            pharmaDept.setDepartmentName("Pharmacie");
            return true;
        } catch (Exception e) {
            log.error("Departments not yet seeded, skipping user seeding: {}", e.getMessage());
            return false;
        }
    }

    private User createUser(String name, String email, Role role, String gender,
                            String address, int age, String lang) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setPassword(encodedPassword);
        u.setRole(role);
        u.setGender(gender);
        u.setAddress(address);
        u.setAge(age);
        u.setPreferredLanguage(lang);
        u.setBirthday(java.sql.Date.valueOf(LocalDate.now().minusYears(age).minusDays(rnd.nextInt(365))));
        return u;
    }

    private User createUser(String name, String email, Role role, String cell,
                            String gender, int age, String address, String lang) {
        User u = createUser(name, email, role, gender, address, age, lang);
        u.setCell(cell);
        return u;
    }

    private String CasablancaAddress() {
        return STREETS[rnd.nextInt(STREETS.length)] + ", Casablanca";
    }

    private void seedAppointments() {
        List<User> allDoctors = new ArrayList<>(doctors);
        userRepository.findAllByRole(Role.DOCTOR).orElse(Collections.emptyList()).forEach(allDoctors::add);

        List<String> firstNames = Arrays.asList("Ahmed", "Mohamed", "Hassan", "Said", "Younes", "Driss",
                "Rachid", "Nabil", "Farid", "Fouad", "Adil", "Mustapha", "Imane", "Noura", "Meryem",
                "Fatima", "Amina", "Khadija", "Zineb", "Souad", "Hafsa", "Selma", "Malika", "Naima",
                "Laila", "Hayat", "Rachida", "Samir", "Khalid", "Reda");
        List<String> lastNames = Arrays.asList("Benali", "Alaoui", "El Fassi", "Ouazzani", "Bennis",
                "Bennani", "Ouahabi", "Sakhi", "Rafiq", "Lamrani", "Benjelloun", "Kabbaj", "Bakkali",
                "Aït Ali", "Belmahi", "Rifi", "Fakhri", "Touzani", "El Bakkali", "Berrada", "Ghazi",
                "El Khayat", "Chraibi", "Mansouri", "El Amrani");
        List<String> phonePrefixes = Arrays.asList("+212 661", "+212 662", "+212 663", "+212 664",
                "+212 665", "+212 666", "+212 667", "+212 668", "+212 669", "+212 670");
        AppointmentStatus[] statuses = {
                AppointmentStatus.COMPLETED, AppointmentStatus.COMPLETED, AppointmentStatus.COMPLETED,
                AppointmentStatus.COMPLETED, AppointmentStatus.COMPLETED, AppointmentStatus.COMPLETED,
                AppointmentStatus.CONFIRMED, AppointmentStatus.PENDING, AppointmentStatus.CANCELLED,
                AppointmentStatus.NO_SHOW, AppointmentStatus.IN_CONSULTATION
        };
        AppointmentPriority[] priorities = {
                AppointmentPriority.NORMAL, AppointmentPriority.NORMAL, AppointmentPriority.NORMAL,
                AppointmentPriority.URGENT, AppointmentPriority.VERY_URGENT
        };

        LocalDate startDate = LocalDate.now().minusMonths(2).withDayOfMonth(1);
        LocalDate endDate = LocalDate.now().plusDays(7);
        LocalDate today = LocalDate.now();

        int apptCount = 0;
        for (LocalDate date = startDate; date.isBefore(endDate); date = date.plusDays(1)) {
            int dayOfWeek = date.getDayOfWeek().getValue();
            if (dayOfWeek == 6 || dayOfWeek == 7) continue;
            int numSlots = 2 + rnd.nextInt(4);
            for (int slot = 0; slot < numSlots && apptCount < 120; slot++) {
                User doc = allDoctors.get(rnd.nextInt(allDoctors.size()));
                boolean hasPatient = !patients.isEmpty() && rnd.nextBoolean();
                User patient = hasPatient ? patients.get(rnd.nextInt(patients.size())) : null;
                String name = patient != null ? patient.getName()
                        : firstNames.get(rnd.nextInt(firstNames.size())) + " " + lastNames.get(rnd.nextInt(lastNames.size()));

                Appointment a = new Appointment();
                a.setName(name);
                a.setEmail(patient != null ? patient.getEmail() : name.toLowerCase().replace(" ", ".") + "@email.ma");
                a.setPhone(patient != null ? patient.getCell() : phonePrefixes.get(rnd.nextInt(phonePrefixes.size())) + "-" + String.format("%03d-%04d", rnd.nextInt(999), rnd.nextInt(9999)));
                a.setGender(patient != null ? patient.getGender() : GENDERS[rnd.nextInt(2)]);
                int age = 15 + rnd.nextInt(65);
                a.setAge(String.valueOf(age));
                a.setBirthday(java.sql.Date.valueOf(LocalDate.now().minusYears(age).minusDays(rnd.nextInt(365))));
                a.setDate(java.sql.Date.valueOf(date));
                int hour = 8 + rnd.nextInt(9);
                int minute = rnd.nextBoolean() ? 0 : 30;
                a.setTime(Time.valueOf(String.format("%02d:%02d:00", hour, minute)));
                a.setStatus(statuses[rnd.nextInt(statuses.length)]);
                a.setPriority(priorities[rnd.nextInt(priorities.length)]);
                a.setNotes("Consultation " + (rnd.nextBoolean() ? "de routine" : "pour suivi médical"));

                if (patient != null) a.setRequestedBy(patient);
                a.setDoctor(doc);

                if (date.isBefore(today) && a.getStatus() != AppointmentStatus.PENDING
                        && a.getStatus() != AppointmentStatus.CONFIRMED) {
                    if (a.getStatus() == AppointmentStatus.COMPLETED) {
                        a.setArrivedAt(LocalDateTime.of(date, java.time.LocalTime.of(hour, minute)));
                        a.setConsultationStartedAt(LocalDateTime.of(date, java.time.LocalTime.of(hour + 1, minute)));
                    } else if (a.getStatus() == AppointmentStatus.NO_SHOW) {
                        a.setNoShowAt(LocalDateTime.of(date, java.time.LocalTime.of(hour + 1, 0)));
                        a.setNotes(a.getNotes() + " — Patient ne s'est pas présenté");
                    } else if (a.getStatus() == AppointmentStatus.CANCELLED) {
                        a.setCancellationReason("Annulé par le patient");
                        a.setCancelledBy("PATIENT");
                    } else if (a.getStatus() == AppointmentStatus.IN_CONSULTATION) {
                        a.setArrivedAt(LocalDateTime.of(date, java.time.LocalTime.of(hour, minute)));
                    }
                }

                appointmentRepository.save(a);
                apptCount++;
            }
        }
        log.info("Seeded {} appointments across {} days", apptCount,
                java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate));
    }

    private void seedPrescriptions() {
        List<User> allDoctors = new ArrayList<>(doctors);
        userRepository.findAllByRole(Role.DOCTOR).orElse(Collections.emptyList()).forEach(allDoctors::add);

        String[] notes = {
                "Traitement pour hypertension artérielle",
                "Antibiothérapie pour infection respiratoire",
                "Traitement antidiabétique",
                "Antalgiques pour douleurs articulaires",
                "Traitement pour hypercholestérolémie",
                "Médicaments pour trouble thyroïdien",
                "Traitement anti-inflammatoire",
                "Médicaments pour allergie saisonnière"
        };

        int rxCount = 0;
        LocalDate start = LocalDate.now().minusMonths(2);
        for (int i = 0; i < patients.size() && rxCount < 40; i++) {
            User pat = patients.get(i);
            User doc = allDoctors.get(rnd.nextInt(allDoctors.size()));
            int numRx = 1 + rnd.nextInt(2);
            for (int j = 0; j < numRx && rxCount < 40; j++) {
                Prescription rx = new Prescription();
                LocalDate rxDate = start.plusDays(rnd.nextInt(60));
                rx.setPrescriptionDate(java.sql.Date.valueOf(rxDate));
                rx.setNotes(notes[rnd.nextInt(notes.length)]);
                rx.setDoctor(doc);
                rx.setPatient(pat);
                rx.setCreatedAt(LocalDateTime.now());
                rx.setUpdatedAt(LocalDateTime.now());

                int numMeds = 1 + rnd.nextInt(4);
                List<Medicine> rxMeds = new ArrayList<>();
                for (int k = 0; k < numMeds; k++) {
                    Medicine med = medicines.get(rnd.nextInt(medicines.size()));
                    if (!rxMeds.contains(med)) {
                        Medicine rxMed = new Medicine();
                        rxMed.setMedicineName(med.getMedicineName());
                        rxMed.setDosageForm(med.getDosageForm());
                        rxMed.setInstructions(med.getInstructions());
                        rxMed.setMedicineStrength(med.getMedicineStrength());
                        rxMed.setPrice(med.getPrice());
                        rxMed.setStock(0);
                        rxMed.setManufacturer(med.getManufacturer());
                        rxMed.setCreatedAt(LocalDateTime.now());
                        rxMed.setUpdatedAt(LocalDateTime.now());
                        rxMeds.add(rxMed);
                    }
                }
                rx.setMedicines(rxMeds);
                prescriptionRepository.save(rx);
                rxCount++;
            }
        }
        log.info("Seeded {} prescriptions", rxCount);
    }

    private void seedLabTests() {
        List<User> allDoctors = new ArrayList<>(doctors);
        userRepository.findAllByRole(Role.DOCTOR).orElse(Collections.emptyList()).forEach(allDoctors::add);

        List<User> labTechs = new ArrayList<>();
        userRepository.findAllByRole(Role.LAB).orElse(Collections.emptyList()).forEach(labTechs::add);

        String[][] testDefs = {
                {"Numération Formule Sanguine", "NFS", "Hémoglobine: 13.2 g/dL, GB: 6800/mm3, Plaquettes: 250000/mm3"},
                {"Glycémie à jeun", "Glycémie", "0.92 g/L"},
                {"Bilan lipidique", "Lipidique", "CT: 1.80 g/L, HDL: 0.45 g/L, LDL: 1.10 g/L, TG: 1.20 g/L"},
                {"Créatinine sanguine", "Créatinine", "9.5 mg/L"},
                {"TSH ultra-sensible", "TSH", "2.4 µUI/mL"},
                {"Bilan hépatique", "Hépatique", "ALAT: 35 U/L, ASAT: 28 U/L, GGT: 22 U/L"},
                {"Ionogramme sanguin", "Ionogramme", "Na+: 140 mEq/L, K+: 4.1 mEq/L, Cl-: 103 mEq/L"},
                {"CRP quantitative", "CRP", "6 mg/L"},
                {"Fer sérique", "Fer sérique", "0.85 mg/L"},
                {"Vitamine D", "Vitamine D", "25-OH-D: 24 ng/mL"},
                {"Hémoglobine glyquée", "HbA1c", "6.8%"},
                {"ECG", "ECG", "Rythme sinusal régulier, FC: 72 bpm"},
                {"Radiographie thoracique", "Radio thorax", "Pas d'opacité parenchymateuse"},
                {"Échographie abdominale", "Écho abdo", "Foie de taille normale, VBP non dilatée"},
                {"Test de grossesse", "β-HCG", "Négatif"}
        };

        LabStatus[] statuses = {LabStatus.VALIDATED, LabStatus.VALIDATED, LabStatus.VALIDATED,
                LabStatus.VALIDATED, LabStatus.COMPLETED, LabStatus.IN_PROGRESS, LabStatus.PENDING};

        int testCount = 0;
        LocalDate start = LocalDate.now().minusMonths(2);
        for (int i = 0; i < patients.size() && testCount < testDefs.length; i++) {
            if (rnd.nextBoolean()) continue;
            User pat = patients.get(i);
            User doc = allDoctors.get(rnd.nextInt(allDoctors.size()));
            User tech = labTechs.isEmpty() ? null : labTechs.get(rnd.nextInt(labTechs.size()));

            TestEntity te = new TestEntity();
            te.setTestName(testDefs[testCount][0]);
            te.setDescription(testDefs[testCount][1]);
            te.setResult(testDefs[testCount][2]);
            te.setStatus(statuses[rnd.nextInt(statuses.length)]);
            te.setPriority(rnd.nextDouble() < 0.8 ? LabPriority.NORMAL : LabPriority.URGENT);
            te.setPatient(pat);
            te.setDoctor(doc);
            te.setLabTechnician(tech);
            LocalDate tDate = start.plusDays(rnd.nextInt(60));
            te.setCollectedAt(LocalDateTime.of(tDate, java.time.LocalTime.of(8, 0)));
            te.setStartedAt(LocalDateTime.of(tDate, java.time.LocalTime.of(9, 0)));
            if (te.getStatus() == LabStatus.VALIDATED || te.getStatus() == LabStatus.COMPLETED) {
                te.setCompletedAt(LocalDateTime.of(tDate, java.time.LocalTime.of(12, 0)));
                if (te.getStatus() == LabStatus.VALIDATED) {
                    te.setValidatedAt(LocalDateTime.of(tDate, java.time.LocalTime.of(14, 0)));
                }
            }
            te.setCreatedAt(LocalDateTime.now());
            te.setUpdatedAt(LocalDateTime.now());
            testRepository.save(te);
            testCount++;
        }
        log.info("Seeded {} lab tests", testCount);
    }

    private void seedDiagnostics() {
        List<User> allDoctors = new ArrayList<>(doctors);
        userRepository.findAllByRole(Role.DOCTOR).orElse(Collections.emptyList()).forEach(allDoctors::add);

        String[] diagResults = {
                "Hypertension artérielle essentielle stade 1",
                "Diabète de type 2",
                "Hypercholestérolémie familiale",
                "Asthme persistant modéré",
                "Lombalgie chronique",
                "Migraine sans aura",
                "Gastro-entérite aiguë",
                "Anémie ferriprive",
                "Hypothyroïdie subclinique",
                "Insuffisance rénale chronique stade 3",
                "Infections urinaires à répétition",
                "Syndrome anxio-dépressif",
                "Arthrose du genou",
                "Bronchite aiguë",
                "Rhinite allergique saisonnière"
        };

        int diagCount = 0;
        LocalDate start = LocalDate.now().minusMonths(2);
        for (int i = 0; i < patients.size() && diagCount < diagResults.length; i++) {
            if (rnd.nextDouble() < 0.3) continue;
            User pat = patients.get(i);
            User doc = allDoctors.get(rnd.nextInt(allDoctors.size()));
            Diagnostics d = new Diagnostics();
            d.setTestDate(java.sql.Date.valueOf(start.plusDays(rnd.nextInt(60))));
            d.setTestResult(diagResults[diagCount]);
            d.setPrice(100 + rnd.nextInt(400));
            d.setDoctor(doc);
            d.setPatient(pat);
            d.setCreatedAt(LocalDateTime.now());
            d.setUpdatedAt(LocalDateTime.now());
            diagnosticsRepository.save(d);
            diagCount++;
        }
        log.info("Seeded {} diagnostics", diagCount);
    }

    private void seedReports() {
        List<User> labTechs = new ArrayList<>();
        userRepository.findAllByRole(Role.LAB).orElse(Collections.emptyList()).forEach(labTechs::add);

        List<TestEntity> allTests = testRepository.findAll();
        if (allTests.isEmpty()) return;

        String[] interpretations = {
                "Résultats dans les normes — patient rassuré",
                "Légère anomalie — surveillance recommandée",
                "Valeur limite — contrôle à 3 mois",
                "Anomalie modérée — traitement à envisager",
                "Résultat critique — consultation spécialisée recommandée"
        };

        int repCount = 0;
        for (int i = 0; i < Math.min(allTests.size(), 10); i++) {
            TestEntity te = allTests.get(i);
            Report r = new Report();
            r.setReportName("Rapport - " + te.getTestName());
            r.setDescription("Compte-rendu d'analyse: " + te.getDescription());
            r.setSampleId("ECH-" + String.format("%06d", 100000 + rnd.nextInt(900000)));
            r.setReportResult(te.getResult());
            r.setInterpretation(interpretations[rnd.nextInt(interpretations.length)]);
            r.setPatient(te.getPatient());
            r.setTestEntity(te);
            r.setTestDate(te.getCollectedAt());
            r.setCreatedAt(LocalDateTime.now());
            r.setUpdatedAt(LocalDateTime.now());
            reportRepository.save(r);
            repCount++;
        }
        log.info("Seeded {} reports", repCount);
    }

    private void seedBillsAndPayments() {
        List<User> allDoctors = new ArrayList<>(doctors);
        userRepository.findAllByRole(Role.DOCTOR).orElse(Collections.emptyList()).forEach(allDoctors::add);
        List<User> pharmacists = new ArrayList<>();
        userRepository.findAllByRole(Role.PHARMACIST).orElse(Collections.emptyList()).forEach(pharmacists::add);
        List<User> receptionists = new ArrayList<>();
        userRepository.findAllByRole(Role.RECEPTIONIST).orElse(Collections.emptyList()).forEach(receptionists::add);

        BillStatus[] billStatuses = {BillStatus.PAID, BillStatus.PAID, BillStatus.PAID,
                BillStatus.PAID, BillStatus.PARTIALLY_PAID, BillStatus.PENDING, BillStatus.ISSUED};
        String[] payMethods = {"CASH", "CARTE_BANCAIRE", "CHEQUE", "VIREMENT", "ASSURANCE"};
        String[] descriptions = {
                "Consultation médicale + médicaments",
                "Analyse de laboratoire",
                "Consultation spécialiste",
                "Hospitalisation (3 jours)",
                "Soins infirmiers",
                "Pharmacie — médicaments prescrits",
                "Bilan sanguin complet",
                "Radio + échographie",
                "Consultation urgences",
                "Suivi grossesse + échographie"
        };

        int billCount = 0;
        LocalDate start = LocalDate.now().minusMonths(2);
        int invoiceSeq = 1;

        for (int i = 0; i < patients.size() && billCount < 30; i++) {
            User pat = patients.get(i);
            if (rnd.nextDouble() < 0.25) continue;
            int numBills = 1 + rnd.nextInt(2);
            for (int j = 0; j < numBills && billCount < 30; j++) {
                User doc = allDoctors.get(rnd.nextInt(allDoctors.size()));
                User pharm = pharmacists.isEmpty() ? null : pharmacists.get(rnd.nextInt(pharmacists.size()));
                User recept = receptionists.isEmpty() ? null : receptionists.get(rnd.nextInt(receptionists.size()));

                int amount = 150 + rnd.nextInt(2000);
                int tvaRate = 20;
                int ht = amount * 100 / (100 + tvaRate);
                int tva = amount - ht;

                Bill bill = new Bill();
                bill.setInvoiceNumber("FAC-2026-" + String.format("%06d", invoiceSeq++));
                bill.setInvoiceType("INVOICE");
                bill.setName(pat.getName());
                bill.setPhone(pat.getCell());
                bill.setEmail(pat.getEmail());
                bill.setAddress(pat.getAddress());
                LocalDate billDate = start.plusDays(rnd.nextInt(60));
                bill.setInvoiceDate(java.sql.Date.valueOf(billDate));
                bill.setTotalAmount(amount);
                bill.setAmountHt(ht);
                bill.setTvaRate(tvaRate);
                bill.setAmountTva(tva);
                bill.setAmountTtc(amount);
                bill.setCurrency("MAD");
                bill.setStatus(billStatuses[rnd.nextInt(billStatuses.length)]);
                bill.setDescription(descriptions[rnd.nextInt(descriptions.length)]);
                bill.setPatient(pat);
                bill.setDoctor(doc);
                bill.setPharmacist(pharm);
                bill.setCreatedAt(LocalDateTime.now());
                bill.setUpdatedAt(LocalDateTime.now());

                if (bill.getStatus() == BillStatus.PAID) {
                    bill.setAmountPaid(amount);
                    bill.setBalance(0);
                } else if (bill.getStatus() == BillStatus.PARTIALLY_PAID) {
                    int partial = amount / 2;
                    bill.setAmountPaid(partial);
                    bill.setBalance(amount - partial);
                } else {
                    bill.setAmountPaid(0);
                    bill.setBalance(amount);
                }
                billRepository.save(bill);

                if (bill.getStatus() == BillStatus.PAID || bill.getStatus() == BillStatus.PARTIALLY_PAID) {
                    int payAmount = bill.getAmountPaid() > 0 ? bill.getAmountPaid() : amount;
                    BillPayment pmt = new BillPayment();
                    pmt.setBill(bill);
                    pmt.setAmount(payAmount);
                    pmt.setPaymentMethod(payMethods[rnd.nextInt(payMethods.length)]);
                    pmt.setPaymentDate(LocalDateTime.of(billDate, java.time.LocalTime.of(10 + rnd.nextInt(6), rnd.nextInt(60))));
                    pmt.setRecordedBy(recept != null ? recept.getName() : "Nadia Bennani");
                    pmt.setNotes("Paiement " + (bill.getStatus() == BillStatus.PARTIALLY_PAID ? "partiel" : "intégral"));
                    pmt.setPaymentStatus(PaymentStatus.CONFIRMED);
                    billPaymentRepository.save(pmt);
                }
                billCount++;
            }
        }
        log.info("Seeded {} bills with payments", billCount);
    }

    private void seedNotifications() {
        List<User> recept = new ArrayList<>();
        userRepository.findAllByRole(Role.RECEPTIONIST).orElse(Collections.emptyList()).forEach(recept::add);
        List<User> pharmacists = new ArrayList<>();
        userRepository.findAllByRole(Role.PHARMACIST).orElse(Collections.emptyList()).forEach(pharmacists::add);

        String[][] notifData = {
                {"APPOINTMENT_NEW", "Nouveau rendez-vous", "Un patient a pris un rendez-vous pour demain", "INFO", "RECEPTIONIST"},
                {"PATIENT_ARRIVED", "Patient arrivé", "Patient signalé arrivé à l'accueil", "INFO", "RECEPTIONIST"},
                {"STOCK_LOW", "Stock faible", "Le stock du Doliprane 1000mg est bas (15 unités restantes)", "WARNING", "PHARMACIST"},
                {"STOCK_LOW", "Stock faible", "Le stock du Lipitor 20mg est bas (8 unités restantes)", "WARNING", "PHARMACIST"},
                {"APPOINTMENT_LATE", "Patient en retard", "Patient Omar Chraibi a 15 min de retard", "WARNING", "RECEPTIONIST"},
                {"LAB_RESULT", "Résultat disponible", "Les analyses de sang de patient Mohamed sont disponibles", "INFO", "DOCTOR"},
                {"PRESCRIPTION_NEW", "Nouvelle ordonnance", "Nouvelle ordonnance prescrite à patient Fatima Benali", "INFO", "PHARMACIST"},
                {"SYSTEM_INFO", "Rapport hebdomadaire", "15 consultations cette semaine", "INFO", "ADMIN"},
                {"URGENT", "Cas urgent", "Patient avec suspicion d'AVC admis aux urgences", "URGENT", "DOCTOR"},
                {"APPOINTMENT_REMINDER", "Rappel rendez-vous", "Rappel: consultation Dr. Benali à 14h30 demain", "INFO", "PATIENT"},
                {"BILL_UNPAID", "Facture impayée", "Facture FAC-2026-000123 en attente de paiement (840 MAD)", "WARNING", "RECEPTIONIST"},
                {"SYSTEM_INFO", "Nouveau mois", "Génération des rapports mensuels du département", "INFO", "ADMIN"},
                {"LAB_RESULT", "Résultat critique", "Glycémie très élevée (2.4 g/L) — patient Latifa Mansouri", "URGENT", "DOCTOR"},
                {"STOCK_EXPIRY", "Médicament proche expiration", "Seretide 250µg expire dans 30 jours", "WARNING", "PHARMACIST"},
                {"APPOINTMENT_CANCELLED", "Rendez-vous annulé", "Patient a annulé son rendez-vous de 11h00", "INFO", "RECEPTIONIST"}
        };

        for (String[] n : notifData) {
            Notification notif = new Notification();
            notif.setType(n[0]);
            notif.setTitle(n[1]);
            notif.setMessage(n[2]);
            notif.setPriority(n[3]);
            String role = n[4];
            notif.setTargetRole(role);
            if ("PATIENT".equals(role) && !patients.isEmpty()) {
                notif.setUserId(patients.get(rnd.nextInt(patients.size())).getId());
            } else if ("DOCTOR".equals(role) && !doctors.isEmpty()) {
                notif.setUserId(doctors.get(rnd.nextInt(doctors.size())).getId());
            }
            notif.setIsRead(rnd.nextBoolean() && rnd.nextBoolean());
            if (notif.getIsRead()) notif.setReadAt(LocalDateTime.now().minusHours(rnd.nextInt(72)));
            notif.setCreatedAt(LocalDateTime.now().minusDays(rnd.nextInt(30)));
            notificationRepository.save(notif);
        }

        log.info("Seeded {} notifications", notifData.length);
    }
}
