package com.hms.projectSpringBoot.security;

import com.hms.projectSpringBoot.hospital.entity.Department;
import com.hms.projectSpringBoot.hospital.repository.DepartmentRepository;
import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds Moroccan demo data when the database is empty.
 * Default password: Demo@2026 (DEMO_PASSWORD / security.demo-password).
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String DOMAIN = "clinique-atlas.ma";

    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${security.demo-password:Demo@2026}")
    private String demoPassword;

    @Override
    public void run(String... args) {
        seedDepartmentsIfEmpty();
        seedUsersIfEmpty();
        assignDepartmentsToExistingDoctors();
    }

    private void seedDepartmentsIfEmpty() {
        if (departmentRepository.count() > 0) {
            return;
        }
        createDept("Cardiologie", "Soins cardiovasculaires — Casablanca");
        createDept("Pédiatrie", "Santé de l'enfant et de l'adolescent");
        createDept("Chirurgie générale", "Interventions chirurgicales générales");
        createDept("Neurologie", "Troubles du système nerveux");
        createDept("Orthopédie", "Os, articulations et traumatologie");
        createDept("Urgences", "Accueil des urgences médicales 24/7");
        createDept("Maternité", "Suivi grossesse et accouchement");
        createDept("Laboratoire", "Analyses médicales et biologie");
        createDept("Pharmacie", "Dispensation des médicaments");
        log.info("Seeded {} Moroccan departments", departmentRepository.count());
    }

    private void createDept(String name, String description) {
        Department d = new Department();
        d.setDepartmentName(name);
        d.setDescription(description);
        departmentRepository.save(d);
    }

    private void seedUsersIfEmpty() {
        if (userRepository.count() > 0) {
            log.info("Users already present ({}), skip user seeding", userRepository.count());
            return;
        }

        String encodedPassword = passwordEncoder.encode(demoPassword);

        seed("Youssef El Amrani", "admin@" + DOMAIN, Role.ADMIN,
                "+212 522-000-001", "AB100001", null, "Casablanca, Maroc", "fr", encodedPassword);

        seed("Dr. Amina Benali", "dr.benali@" + DOMAIN, Role.DOCTOR,
                "+212 661-100-200", "BE220002", null, "Casablanca, Maarif", "fr", encodedPassword);

        seed("Dr. Karim Alaoui", "dr.alaoui@" + DOMAIN, Role.DOCTOR,
                "+212 662-200-300", "AL330003", null, "Rabat, Agdal", "fr", encodedPassword);

        seed("Sara Idrissi", "pharma@" + DOMAIN, Role.PHARMACIST,
                "+212 663-300-400", "ID440004", null, "Casablanca, Ain Diab", "fr", encodedPassword);

        seed("Hassan Tazi", "labo@" + DOMAIN, Role.LAB,
                "+212 664-400-500", "TA550005", null, "Casablanca, Sidi Bernoussi", "fr", encodedPassword);

        seed("Nadia Bennani", "reception@" + DOMAIN, Role.RECEPTIONIST,
                "+212 665-500-600", "BE660006", null, "Casablanca, Centre-ville", "fr", encodedPassword);

        seed("Fatima Zahra", "infirmiere@" + DOMAIN, Role.NURSE,
                "+212 666-600-700", "ZA770007", null, "Mohammedia", "fr", encodedPassword);

        seed("Omar Chraibi", "patient@" + DOMAIN, Role.PATIENT,
                "+212 667-700-800", "CH880008", "AMO-2026-001", "Casablanca, Hay Hassani", "fr", encodedPassword);

        seed("Salma Ouazzani", "patient2@" + DOMAIN, Role.PATIENT,
                "+212 668-800-900", "OU990009", "AMO-2026-002", "Rabat, Hassan", "en", encodedPassword);

        // Backward-compatible aliases used in older docs / screenshots
        seed("Admin (legacy)", "admin@gmail.com", Role.ADMIN,
                "+212 522-000-001", "AB100001", null, "Casablanca, Maroc", "en", encodedPassword);
        seed("Dr. Amina Benali", "raju@gmail.com", Role.DOCTOR,
                "+212 661-100-200", "BE220002", null, "Casablanca, Maarif", "en", encodedPassword);
        seed("Sara Idrissi", "pha@gmail.com", Role.PHARMACIST,
                "+212 663-300-400", "ID440004", null, "Casablanca", "en", encodedPassword);
        seed("Hassan Tazi", "rblannk@gmail.com", Role.LAB,
                "+212 664-400-500", "TA550005", null, "Casablanca", "en", encodedPassword);
        seed("Nadia Bennani", "recep@gmail.com", Role.RECEPTIONIST,
                "+212 665-500-600", "BE660006", null, "Casablanca", "en", encodedPassword);
        seed("Omar Chraibi", "child@gmail.com", Role.PATIENT,
                "+212 667-700-800", "CH880008", "AMO-2026-001", "Casablanca", "en", encodedPassword);
        seed("Dr. Karim Alaoui", "doctor@gmail.com", Role.DOCTOR,
                "+212 662-200-300", "AL330003", null, "Rabat", "en", encodedPassword);
        seed("Omar Chraibi", "patient@gmail.com", Role.PATIENT,
                "+212 667-700-800", "CH880008", "AMO-2026-001", "Casablanca", "en", encodedPassword);

        log.info("Seeded {} demo users (Maroc) with password from security.demo-password", userRepository.count());
        log.info("Demo password (dev only): {}", demoPassword);
    }

    private void seed(String name, String email, Role role, String phone, String cin,
                      String amo, String address, String lang, String encodedPassword) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(encodedPassword);
        user.setRole(role);
        user.setCell(phone);
        user.setCin(cin);
        user.setAmoNumber(amo);
        user.setGender("Other");
        user.setAddress(address);
        user.setAge(30);
        user.setPreferredLanguage(lang);
        userRepository.save(user);
        log.info("Created demo user: {} ({})", email, role);
    }

    private void assignDepartmentsToExistingDoctors() {
        try {
            Department cardio = departmentRepository.findByDepartmentName("Cardiologie");
            Department neuro = departmentRepository.findByDepartmentName("Neurologie");
            
            userRepository.findAll().forEach(user -> {
                if (user.getRole() == Role.DOCTOR && user.getDepartment() == null) {
                    if (user.getName().contains("Amina")) {
                        user.setDepartment(cardio);
                        user.setDoctorSpeciality("Consultante — Cardiologie");
                        user.setDoctorDegree("MBBS, MD (Cardiologie), FCPS");
                        userRepository.save(user);
                        log.info("Updated department for doctor: {}", user.getEmail());
                    } else if (user.getName().contains("Karim")) {
                        user.setDepartment(neuro);
                        user.setDoctorSpeciality("Consultant — Neurologie");
                        user.setDoctorDegree("MBBS, MD (Neurologie), FACP (USA)");
                        userRepository.save(user);
                        log.info("Updated department for doctor: {}", user.getEmail());
                    }
                }
            });
        } catch (Exception e) {
            log.error("Error updating doctor departments: {}", e.getMessage());
        }
    }
}
