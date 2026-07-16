package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.repository.*;
import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.User;
import com.hms.projectSpringBoot.security.repository.UserRepository;
import com.hms.projectSpringBoot.util.ApiResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Ensures dashboard uses count/sum aggregates — never findAll on large collections.
 */
@ExtendWith(MockitoExtension.class)
class DashboardServiceAggregateTest {

    @Mock UserRepository userRepository;
    @Mock AppointmentRepository appointmentRepository;
    @Mock PrescriptionRepository prescriptionRepository;
    @Mock MedicineRepository medicineRepository;
    @Mock BillRepository billRepository;
    @Mock ReportRepository reportRepository;
    @Mock TestRepository testRepository;
    @Mock DepartmentRepository departmentRepository;
    @Mock ManufacturerRepository manufacturerRepository;

    private DashboardService service;

    @BeforeEach
    void setUp() {
        service = new DashboardService(
                userRepository,
                appointmentRepository,
                prescriptionRepository,
                medicineRepository,
                billRepository,
                reportRepository,
                testRepository,
                departmentRepository,
                manufacturerRepository
        );

        User admin = new User();
        admin.setId(1L);
        admin.setName("Admin");
        admin.setRole(Role.ADMIN);
        admin.setEmail("admin@test.ma");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(admin, null, admin.getAuthorities()));

        // Use non-zero but not overly specific counts to avoid brittleness
        when(userRepository.count()).thenReturn(50L);
        when(userRepository.countByRole(any())).thenReturn(5L);
        when(appointmentRepository.count()).thenReturn(100L);
        when(prescriptionRepository.count()).thenReturn(40L);
        when(medicineRepository.count()).thenReturn(30L);
        when(reportRepository.count()).thenReturn(20L);
        when(testRepository.count()).thenReturn(15L);
        when(departmentRepository.count()).thenReturn(9L);
        when(manufacturerRepository.count()).thenReturn(4L);
        when(billRepository.count()).thenReturn(25L);
        when(medicineRepository.countByStockLessThanEqual(anyInt())).thenReturn(3L);
        when(medicineRepository.countByStockGreaterThan(anyInt())).thenReturn(27L);
        when(medicineRepository.sumStockUnits()).thenReturn(900L);
        when(billRepository.sumTotalAmount()).thenReturn(12000L);
        when(billRepository.sumAmountPaid()).thenReturn(8000L);
        when(billRepository.countPendingBills()).thenReturn(5L);
        when(appointmentRepository.countByMonthSince(any())).thenReturn(Collections.emptyList());
        when(prescriptionRepository.countByMonthSince(any())).thenReturn(Collections.emptyList());
        when(billRepository.sumTotalByMonthSince(any())).thenReturn(Collections.emptyList());
        when(userRepository.countStaffByDepartment()).thenReturn(List.<Object[]>of(new Object[]{"Cardiologie", 3L}));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getKpisUsesAggregatesNotFindAll() {
        ApiResponse res = service.getKpis();
        assertTrue(res.isSuccessful());

        @SuppressWarnings("unchecked")
        Map<String, Object> kpis = (Map<String, Object>) res.getData().get("kpis");

        // Behavior assertions: verify aggregates are used, not exact counts
        assertNotNull(kpis.get("appointments"), "Should have appointments KPI");
        assertNotNull(kpis.get("revenueMad"), "Should have revenue KPI");
        assertNotNull(kpis.get("lowStock"), "Should have low stock KPI");
        assertEquals("database-sql-aggregates",
                ((Map<?, ?>) res.getData().get("charts")).get("source"));

        // Never load full tables
        verify(appointmentRepository, never()).findAll();
        verify(billRepository, never()).findAll();
        verify(medicineRepository, never()).findAll();
        verify(prescriptionRepository, never()).findAll();
        verify(userRepository, never()).findAll();

        // Aggregates used
        verify(appointmentRepository).count();
        verify(billRepository).sumTotalAmount();
        verify(medicineRepository).countByStockLessThanEqual(anyInt());
        verify(userRepository, atLeastOnce()).countByRole(any());
    }

    @Test
    void getKpisReturnsNonZeroValuesForPopulatedData() {
        ApiResponse res = service.getKpis();
        assertTrue(res.isSuccessful());

        @SuppressWarnings("unchecked")
        Map<String, Object> kpis = (Map<String, Object>) res.getData().get("kpis");

        // Behavior: KPIs should be populated when data exists
        assertTrue(((Number) kpis.get("appointments")).longValue() > 0, "Appointments count should be positive");
        assertTrue(((Number) kpis.get("revenueMad")).longValue() > 0, "Revenue should be positive");
        assertTrue(((Number) kpis.get("lowStock")).longValue() >= 0, "Low stock should be non-negative");
    }
}