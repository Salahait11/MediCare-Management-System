package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.entity.Appointment;
import com.hms.projectSpringBoot.hospital.entity.Notification;
import com.hms.projectSpringBoot.hospital.repository.NotificationRepository;
import com.hms.projectSpringBoot.security.SecurityUtils;
import com.hms.projectSpringBoot.security.entity.Role;
import com.hms.projectSpringBoot.security.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public void notifyReception(String type, String title, String message, Map<String, Object> payload) {
        Notification n = Notification.createForReception(type, title, message, payload);
        notificationRepository.save(n);
        log.debug("Reception notification: {} - {}", type, title);
    }

    @Transactional
    public void notifyDoctor(Long doctorId, String type, String title, String message, Map<String, Object> payload) {
        Notification n = Notification.createForDoctor(doctorId, type, title, message, payload);
        notificationRepository.save(n);
        log.debug("Doctor {} notification: {} - {}", doctorId, type, title);
    }

    @Transactional
    public void notifyPharmacist(String type, String title, String message, Map<String, Object> payload) {
        Notification n = Notification.createForPharmacist(type, title, message, payload);
        notificationRepository.save(n);
        log.debug("Pharmacist notification: {} - {}", type, title);
    }

    @Transactional
    public void notifyLab(String type, String title, String message, Map<String, Object> payload) {
        Notification n = Notification.createForLab(type, title, message, payload);
        notificationRepository.save(n);
        log.debug("Lab notification: {} - {}", type, title);
    }

    @Transactional
    public void notifyAdmin(String type, String title, String message, Map<String, Object> payload) {
        Notification n = Notification.createForAdmin(type, title, message, payload);
        notificationRepository.save(n);
        log.debug("Admin notification: {} - {}", type, title);
    }

    @Transactional
    public void broadcastToRole(String role, String type, String title, String message, Map<String, Object> payload) {
        Notification n = new Notification();
        n.setTargetRole(role);
        n.setType(type);
        n.setTitle(title);
        n.setMessage(message);
        n.setPayload(Notification.toJson(payload));
        notificationRepository.save(n);
    }

    public Page<Notification> getMyNotifications(Pageable pageable) {
        User current = SecurityUtils.currentUser();
        if (current == null) {
            return Page.empty(pageable);
        }
        String tenantId = SecurityUtils.currentTenantId(current);
        return notificationRepository.findForUser(tenantId, current.getId(), current.getRole().name(), pageable);
    }

    public Page<Notification> getRoleNotifications(String role, Pageable pageable) {
        User current = SecurityUtils.currentUser();
        if (current == null) {
            return Page.empty(pageable);
        }
        String tenantId = SecurityUtils.currentTenantId(current);
        return notificationRepository.findByTenantIdAndTargetRoleOrderByCreatedAtDesc(tenantId, role, pageable);
    }

    public long getUnreadCount() {
        User current = SecurityUtils.currentUser();
        if (current == null) return 0;
        String tenantId = SecurityUtils.currentTenantId(current);
        return notificationRepository.countByTenantIdAndUserIdAndIsReadFalse(tenantId, current.getId()) +
               notificationRepository.countByTenantIdAndTargetRoleAndIsReadFalse(tenantId, current.getRole().name());
    }

    @Transactional
    public void markAsRead(List<Long> ids) {
        notificationRepository.markAsRead(ids, LocalDateTime.now());
    }

    @Transactional
    public void markAllAsRead() {
        User current = SecurityUtils.currentUser();
        if (current == null) return;
        String tenantId = SecurityUtils.currentTenantId(current);
        List<Notification> unread = notificationRepository.findForUser(tenantId, current.getId(), current.getRole().name(), Pageable.unpaged()).getContent();
        if (!unread.isEmpty()) {
            notificationRepository.markAsRead(unread.stream().map(Notification::getId).toList(), LocalDateTime.now());
        }
    }

    // Convenience methods for common notification triggers

    @Transactional
    public void onNewAppointment(Appointment appointment) {
        Map<String, Object> payload = Map.of(
            "appointmentId", appointment.getId(),
            "patientName", appointment.getName(),
            "date", appointment.getDate(),
            "time", appointment.getTime(),
            "doctor", appointment.getDoctor() != null ? appointment.getDoctor().getName() : "Unassigned"
        );

        // Reception gets notified of new appointments
        notifyReception("APPOINTMENT_NEW", "Nouveau RDV", 
            "Nouveau rendez-vous pour " + appointment.getName(), payload);

        // If doctor assigned, notify them
        if (appointment.getDoctor() != null && appointment.getDoctor().getId() != null) {
            notifyDoctor(appointment.getDoctor().getId(), "APPOINTMENT_NEW", "Nouveau RDV assigné",
                "Vous avez un nouveau rendez-vous avec " + appointment.getName(), payload);
        }
    }

    @Transactional
    public void onPatientArrived(Appointment appointment) {
        Map<String, Object> payload = Map.of(
            "appointmentId", appointment.getId(),
            "patientName", appointment.getName(),
            "doctor", appointment.getDoctor() != null ? appointment.getDoctor().getName() : "N/A"
        );

        // Reception
        notifyReception("PATIENT_ARRIVED", "Patient arrivé", 
            appointment.getName() + " est arrivé", payload);

        // Doctor
        if (appointment.getDoctor() != null && appointment.getDoctor().getId() != null) {
            notifyDoctor(appointment.getDoctor().getId(), "PATIENT_ARRIVED", "Patient arrivé",
                appointment.getName() + " est dans la salle d'attente", payload);
        }
    }

    @Transactional
    public void onPatientLate(Appointment appointment) {
        Map<String, Object> payload = Map.of(
            "appointmentId", appointment.getId(),
            "patientName", appointment.getName(),
            "scheduledTime", appointment.getTime(),
            "delayMinutes", 15
        );

        notifyReception("PATIENT_LATE", "Patient en retard", 
            appointment.getName() + " est en retard de 15+ min", payload);

        if (appointment.getDoctor() != null && appointment.getDoctor().getId() != null) {
            notifyDoctor(appointment.getDoctor().getId(), "PATIENT_LATE", "Patient en retard",
                appointment.getName() + " n'est pas encore arrivé", payload);
        }
    }

    @Transactional
    public void onNoShow(Appointment appointment) {
        Map<String, Object> payload = Map.of(
            "appointmentId", appointment.getId(),
            "patientName", appointment.getName()
        );

        notifyReception("PATIENT_NO_SHOW", "Patient absent", 
            appointment.getName() + " ne s'est pas présenté", payload);
    }

    @Transactional
    public void onLabResultReady(Long labId, Long patientId, String testName) {
        Map<String, Object> payload = Map.of(
            "labId", labId,
            "patientId", patientId,
            "testName", testName
        );
        notifyLab("LAB_RESULT_READY", "Résultat prêt", 
            "Résultat disponible pour " + testName, payload);
    }

    @Transactional
    public void onPrescriptionNew(Long prescriptionId, String patientName, String doctorName) {
        Map<String, Object> payload = Map.of(
            "prescriptionId", prescriptionId,
            "patientName", patientName,
            "doctorName", doctorName
        );
        notifyPharmacist("PRESCRIPTION_NEW", "Nouvelle ordonnance", 
            "Nouvelle ordonnance pour " + patientName + " (Dr " + doctorName + ")", payload);
    }

    @Transactional
    public void onStockLow(String medicineName, int currentStock, int threshold) {
        Map<String, Object> payload = Map.of(
            "medicineName", medicineName,
            "currentStock", currentStock,
            "threshold", threshold
        );
        notifyPharmacist("STOCK_LOW", "Stock faible", 
            medicineName + " : stock à " + currentStock + " (seuil: " + threshold + ")", payload);
    }
}