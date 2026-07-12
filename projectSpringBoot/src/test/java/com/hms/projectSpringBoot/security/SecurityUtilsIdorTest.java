package com.hms.projectSpringBoot.security;

import com.hms.projectSpringBoot.hospital.entity.Appointment;
import com.hms.projectSpringBoot.hospital.entity.Bill;
import com.hms.projectSpringBoot.hospital.entity.Prescription;
import com.hms.projectSpringBoot.hospital.entity.Report;
import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * IDOR rules: patients only see own clinical data; doctors only own schedule when not elevated staff.
 */
class SecurityUtilsIdorTest {

    private static User user(long id, Role role, String email) {
        User u = new User();
        u.setId(id);
        u.setRole(role);
        u.setEmail(email);
        u.setName("User " + id);
        return u;
    }

    @Test
    void patientCannotAccessOtherPatientResource() {
        User patient = user(1L, Role.PATIENT, "p1@test.ma");
        assertFalse(SecurityUtils.canAccessPatientResource(patient, 2L));
        assertTrue(SecurityUtils.canAccessPatientResource(patient, 1L));
    }

    @Test
    void staffCanAccessAnyPatientResource() {
        User doctor = user(10L, Role.DOCTOR, "d@test.ma");
        assertTrue(SecurityUtils.canAccessPatientResource(doctor, 99L));
    }

    @Test
    void patientOnlyOwnAppointments() {
        User patient = user(1L, Role.PATIENT, "p1@test.ma");
        User other = user(2L, Role.PATIENT, "p2@test.ma");

        Appointment own = new Appointment();
        own.setRequestedBy(patient);
        own.setEmail("p1@test.ma");

        Appointment foreign = new Appointment();
        foreign.setRequestedBy(other);
        foreign.setEmail("p2@test.ma");

        assertTrue(SecurityUtils.canAccessAppointment(patient, own));
        assertFalse(SecurityUtils.canAccessAppointment(patient, foreign));
    }

    @Test
    void patientCanSeePublicBookingByEmail() {
        User patient = user(1L, Role.PATIENT, "p1@test.ma");
        Appointment publicBooking = new Appointment();
        publicBooking.setRequestedBy(null);
        publicBooking.setEmail("p1@test.ma");
        assertTrue(SecurityUtils.canAccessAppointment(patient, publicBooking));
    }

    @Test
    void doctorOnlyOwnAppointments() {
        User doctor = user(5L, Role.DOCTOR, "doc@test.ma");
        User otherDoc = user(6L, Role.DOCTOR, "doc2@test.ma");

        Appointment mine = new Appointment();
        mine.setDoctor(doctor);
        Appointment theirs = new Appointment();
        theirs.setDoctor(otherDoc);

        assertTrue(SecurityUtils.canAccessAppointment(doctor, mine));
        assertFalse(SecurityUtils.canAccessAppointment(doctor, theirs));
    }

    @Test
    void receptionistSeesAllAppointments() {
        User reception = user(3L, Role.RECEPTIONIST, "r@test.ma");
        Appointment any = new Appointment();
        any.setDoctor(user(99L, Role.DOCTOR, "x@test.ma"));
        assertTrue(SecurityUtils.canAccessAppointment(reception, any));
        assertTrue(SecurityUtils.canViewAllAppointments(reception));
    }

    @Test
    void patientCannotQueryOtherPatientId() {
        User patient = user(1L, Role.PATIENT, "p1@test.ma");
        assertTrue(SecurityUtils.canQueryAsPatientId(patient, 1L));
        assertFalse(SecurityUtils.canQueryAsPatientId(patient, 2L));
    }

    @Test
    void doctorCannotQueryOtherDoctorIdForSchedule() {
        User doctor = user(5L, Role.DOCTOR, "doc@test.ma");
        assertTrue(SecurityUtils.canQueryAsDoctorId(doctor, 5L));
        assertFalse(SecurityUtils.canQueryAsDoctorId(doctor, 6L));
    }

    @Test
    void adminCanQueryAnyDoctorId() {
        User admin = user(1L, Role.ADMIN, "a@test.ma");
        assertTrue(SecurityUtils.canQueryAsDoctorId(admin, 6L));
    }

    @Test
    void billAccessPatientScoped() {
        User patient = user(1L, Role.PATIENT, "p1@test.ma");
        User other = user(2L, Role.PATIENT, "p2@test.ma");
        Bill own = new Bill();
        own.setPatient(patient);
        Bill foreign = new Bill();
        foreign.setPatient(other);
        assertTrue(SecurityUtils.canAccessBill(patient, own));
        assertFalse(SecurityUtils.canAccessBill(patient, foreign));
    }

    @Test
    void prescriptionAccessDoctorScoped() {
        User doctor = user(5L, Role.DOCTOR, "doc@test.ma");
        User other = user(6L, Role.DOCTOR, "doc2@test.ma");
        Prescription mine = new Prescription();
        mine.setDoctor(doctor);
        Prescription theirs = new Prescription();
        theirs.setDoctor(other);
        assertTrue(SecurityUtils.canAccessPrescription(doctor, mine));
        assertFalse(SecurityUtils.canAccessPrescription(doctor, theirs));
    }

    @Test
    void reportAccessPatientScoped() {
        User patient = user(1L, Role.PATIENT, "p1@test.ma");
        Report own = new Report();
        own.setPatient(patient);
        Report foreign = new Report();
        foreign.setPatient(user(2L, Role.PATIENT, "p2@test.ma"));
        assertTrue(SecurityUtils.canAccessReport(patient, own));
        assertFalse(SecurityUtils.canAccessReport(patient, foreign));
        assertTrue(SecurityUtils.canAccessReport(user(9L, Role.LAB, "lab@test.ma"), foreign));
    }
}
