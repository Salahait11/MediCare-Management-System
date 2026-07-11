package com.hms.projectSpringBoot.security;

import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds demo users when the database is empty (typical first Docker start).
 * Default password for all demo accounts: 123
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String DEMO_PASSWORD = "123";

    private final UserRepository userRepository;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Users already present ({}), skip seeding", userRepository.count());
            return;
        }

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
        String encodedPassword = encoder.encode(DEMO_PASSWORD);

        seed("Admin", "admin@gmail.com", Role.ADMIN, encodedPassword);
        seed("Doctor Raju", "raju@gmail.com", Role.DOCTOR, encodedPassword);
        seed("Pharmacist", "pha@gmail.com", Role.PHARMACIST, encodedPassword);
        seed("Laboratorist", "rblannk@gmail.com", Role.LAB, encodedPassword);
        seed("Receptionist", "recep@gmail.com", Role.RECEPTIONIST, encodedPassword);
        seed("Patient Child", "child@gmail.com", Role.PATIENT, encodedPassword);
        // Extra accounts from original dump / docs
        seed("Patient", "patient@gmail.com", Role.PATIENT, encodedPassword);
        seed("Doctor", "doctor@gmail.com", Role.DOCTOR, encodedPassword);

        log.info("Seeded {} demo users with password '{}'", userRepository.count(), DEMO_PASSWORD);
    }

    private void seed(String name, String email, Role role, String encodedPassword) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(encodedPassword);
        user.setRole(role);
        user.setGender("Other");
        user.setAddress("Hospital");
        user.setAge(30);
        userRepository.save(user);
        log.info("Created demo user: {} ({})", email, role);
    }
}
