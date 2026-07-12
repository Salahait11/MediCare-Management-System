package com.hms.projectSpringBoot.hospital.entity;

import com.hms.projectSpringBoot.security.entity.User;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Guardrail: associations must be LAZY by default (fetch plans load what is needed).
 */
class FetchTypePolicyTest {

    @Test
    void userDepartmentAndProfilesAreLazy() throws Exception {
        assertLazy(User.class, "department");
        assertLazy(User.class, "doctorProfile");
        assertLazy(User.class, "nurseProfile");
        assertLazy(User.class, "patientProfile");
    }

    @Test
    void appointmentActorsAreLazy() throws Exception {
        assertLazy(Appointment.class, "doctor");
        assertLazy(Appointment.class, "requestedBy");
    }

    @Test
    void billAssociationsAreLazy() throws Exception {
        assertLazy(Bill.class, "patient");
        assertLazy(Bill.class, "doctor");
        assertLazy(Bill.class, "pharmacist");
        assertLazy(Bill.class, "medicineList");
    }

    @Test
    void departmentUsersAreLazy() throws Exception {
        assertLazy(Department.class, "users");
    }

    @Test
    void prescriptionAssociationsAreLazy() throws Exception {
        assertLazy(Prescription.class, "doctor");
        assertLazy(Prescription.class, "patient");
        assertLazy(Prescription.class, "medicines");
        assertLazy(Prescription.class, "TestEntityList");
    }

    @Test
    void reportAndMedicineAreLazy() throws Exception {
        assertLazy(Report.class, "patient");
        assertLazy(Report.class, "testEntity");
        assertLazy(Medicine.class, "manufacturer");
    }

    private static void assertLazy(Class<?> type, String fieldName) throws Exception {
        Field field = type.getDeclaredField(fieldName);
        ManyToOne m2o = field.getAnnotation(ManyToOne.class);
        if (m2o != null) {
            assertEquals(FetchType.LAZY, m2o.fetch(), type.getSimpleName() + "." + fieldName);
            return;
        }
        OneToOne o2o = field.getAnnotation(OneToOne.class);
        if (o2o != null) {
            assertEquals(FetchType.LAZY, o2o.fetch(), type.getSimpleName() + "." + fieldName);
            return;
        }
        OneToMany o2m = field.getAnnotation(OneToMany.class);
        if (o2m != null) {
            assertEquals(FetchType.LAZY, o2m.fetch(), type.getSimpleName() + "." + fieldName);
            return;
        }
        ManyToMany m2m = field.getAnnotation(ManyToMany.class);
        if (m2m != null) {
            assertEquals(FetchType.LAZY, m2m.fetch(), type.getSimpleName() + "." + fieldName);
            return;
        }
        fail("No association annotation on " + type.getSimpleName() + "." + fieldName);
    }
}
