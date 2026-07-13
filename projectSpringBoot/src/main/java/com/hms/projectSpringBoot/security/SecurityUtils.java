package com.hms.projectSpringBoot.security;

import com.hms.projectSpringBoot.hospital.entity.Appointment;
import com.hms.projectSpringBoot.hospital.entity.Bill;
import com.hms.projectSpringBoot.hospital.entity.Diagnostics;
import com.hms.projectSpringBoot.hospital.entity.Prescription;
import com.hms.projectSpringBoot.hospital.entity.Report;
import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.TenantScopedEntity;
import com.hms.projectSpringBoot.security.entity.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Resource-level access checks (IDOR prevention).
 * Call from services after authentication — never trust client-supplied patient/doctor IDs alone.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof User user)) {
            return null;
        }
        return user;
    }

    public static boolean isRole(User user, Role role) {
        return user != null && user.getRole() == role;
    }

    public static boolean isPatient(User user) {
        return isRole(user, Role.PATIENT);
    }

    public static boolean isDoctor(User user) {
        return isRole(user, Role.DOCTOR);
    }

    public static boolean isAdmin(User user) {
        return isRole(user, Role.ADMIN);
    }

    public static boolean isPharmacist(User user) {
        return isRole(user, Role.PHARMACIST);
    }

    public static String currentTenantId(User user) {
        if (user == null || user.getTenantId() == null || user.getTenantId().isBlank()) {
            return TenantScopedEntity.DEFAULT_TENANT_ID;
        }
        return user.getTenantId();
    }

    public static boolean sameTenant(User current, TenantScopedEntity resource) {
        if (current == null || resource == null) {
            return false;
        }
        String resourceTenant = resource.getTenantId();
        if (resourceTenant == null || resourceTenant.isBlank()) {
            resourceTenant = TenantScopedEntity.DEFAULT_TENANT_ID;
        }
        return currentTenantId(current).equals(resourceTenant);
    }

    public static boolean isLab(User user) {
        return isRole(user, Role.LAB);
    }

    /** Reception / nursing / admin — full appointment schedule. */
    public static boolean canViewAllAppointments(User user) {
        return isAdmin(user) || isRole(user, Role.RECEPTIONIST) || isRole(user, Role.NURSE);
    }

    /** Clinical staff who may browse all patient bills/prescriptions/reports. */
    public static boolean canViewAllPatientRecords(User user) {
        return isAdmin(user)
                || isRole(user, Role.RECEPTIONIST)
                || isRole(user, Role.NURSE)
                || isRole(user, Role.PHARMACIST)
                || isRole(user, Role.LAB)
                || isDoctor(user);
    }

    /**
     * Patients only own resources; staff can access any patient resource.
     */
    public static boolean canAccessPatientResource(User current, Long resourcePatientId) {
        if (current == null) {
            return false;
        }
        if (!isPatient(current)) {
            return true;
        }
        return resourcePatientId != null && resourcePatientId.equals(current.getId());
    }

    /**
     * Patient may only query their own id; doctor may only query their own id unless elevated staff.
     */
    public static boolean canQueryAsPatientId(User current, Long patientId) {
        if (current == null || patientId == null) {
            return false;
        }
        if (isPatient(current)) {
            return patientId.equals(current.getId());
        }
        return canViewAllPatientRecords(current) || isAdmin(current);
    }

    public static boolean canQueryAsDoctorId(User current, Long doctorId) {
        if (current == null || doctorId == null) {
            return false;
        }
        if (isDoctor(current)) {
            return doctorId.equals(current.getId()) || canViewAllAppointments(current);
        }
        return canViewAllAppointments(current)
                || isAdmin(current)
                || isPharmacist(current)
                || isLab(current)
                || isRole(current, Role.RECEPTIONIST)
                || isRole(current, Role.NURSE);
    }

    // ---- Appointments ----

    public static boolean canAccessAppointment(User current, Appointment a) {
        if (current == null || a == null) {
            return false;
        }
        if (!sameTenant(current, a)) {
            return false;
        }
        if (canViewAllAppointments(current)) {
            return true;
        }
        if (isDoctor(current)) {
            return a.getDoctor() != null
                    && a.getDoctor().getId() != null
                    && a.getDoctor().getId().equals(current.getId());
        }
        if (isPatient(current)) {
            if (a.getRequestedBy() != null
                    && a.getRequestedBy().getId() != null
                    && a.getRequestedBy().getId().equals(current.getId())) {
                return true;
            }
            // Public RDV linked only by email
            return current.getEmail() != null
                    && a.getEmail() != null
                    && current.getEmail().equalsIgnoreCase(a.getEmail());
        }
        return false;
    }

    // ---- Bills ----

    public static boolean canAccessBill(User current, Bill bill) {
        if (current == null || bill == null) {
            return false;
        }
        if (!sameTenant(current, bill)) {
            return false;
        }
        if (isAdmin(current) || isPharmacist(current) || isRole(current, Role.RECEPTIONIST)) {
            return true;
        }
        if (isDoctor(current)) {
            return bill.getDoctor() != null
                    && bill.getDoctor().getId() != null
                    && bill.getDoctor().getId().equals(current.getId());
        }
        if (isPatient(current)) {
            Long pid = bill.getPatient() != null ? bill.getPatient().getId() : null;
            return canAccessPatientResource(current, pid);
        }
        return false;
    }

    // ---- Prescriptions ----

    public static boolean canAccessPrescription(User current, Prescription rx) {
        if (current == null || rx == null) {
            return false;
        }
        if (!sameTenant(current, rx)) {
            return false;
        }
        if (isAdmin(current) || isRole(current, Role.NURSE) || isPharmacist(current)) {
            return true;
        }
        if (isDoctor(current)) {
            return rx.getDoctor() != null
                    && rx.getDoctor().getId() != null
                    && rx.getDoctor().getId().equals(current.getId());
        }
        if (isPatient(current)) {
            Long pid = rx.getPatient() != null ? rx.getPatient().getId() : null;
            return canAccessPatientResource(current, pid);
        }
        return false;
    }

    // ---- Reports ----

    public static boolean canAccessReport(User current, Report report) {
        if (current == null || report == null) {
            return false;
        }
        if (!sameTenant(current, report)) {
            return false;
        }
        if (isAdmin(current) || isLab(current) || isDoctor(current) || isRole(current, Role.NURSE)) {
            return true;
        }
        if (isPatient(current)) {
            Long pid = report.getPatient() != null ? report.getPatient().getId() : null;
            return canAccessPatientResource(current, pid);
        }
        return false;
    }

    // ---- Diagnostics ----

    public static boolean canAccessDiagnostics(User current, Diagnostics d) {
        if (current == null || d == null) {
            return false;
        }
        if (!sameTenant(current, d)) {
            return false;
        }
        if (isAdmin(current) || isLab(current) || isRole(current, Role.NURSE)) {
            return true;
        }
        if (isDoctor(current)) {
            return d.getDoctor() != null
                    && d.getDoctor().getId() != null
                    && d.getDoctor().getId().equals(current.getId());
        }
        if (isPatient(current)) {
            Long pid = d.getPatient() != null ? d.getPatient().getId() : null;
            return canAccessPatientResource(current, pid);
        }
        return false;
    }

    public static ApiDenied denied(String message) {
        return new ApiDenied(message != null ? message : "Access denied.");
    }

    /** Lightweight result for services that prefer a message over boolean. */
    public record ApiDenied(String message) {
    }
}
