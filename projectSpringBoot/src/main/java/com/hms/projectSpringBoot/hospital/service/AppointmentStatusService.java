package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.entity.Appointment;
import com.hms.projectSpringBoot.hospital.entity.AppointmentStatus;
import com.hms.projectSpringBoot.hospital.repository.AppointmentRepository;
import com.hms.projectSpringBoot.security.SecurityUtils;
import com.hms.projectSpringBoot.security.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@EnableScheduling
public class AppointmentStatusService {

    private final AppointmentRepository appointmentRepository;

    /**
     * Runs every 5 minutes to detect late arrivals.
     * CONFIRMED appointments where scheduled time + 15 min has passed
     * and patient hasn't arrived are marked as LATE.
     */
    @Scheduled(fixedRate = 300_000) // 5 minutes
    @Transactional
    public void detectLateAppointments() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        
        // 15 minutes threshold for late
        LocalTime lateThreshold = now.minusMinutes(15);
        
        List<Appointment> confirmedAppointments = appointmentRepository.findByDateAndStatus(
                java.sql.Date.valueOf(today), AppointmentStatus.CONFIRMED);
        
        int updated = 0;
        for (Appointment appt : confirmedAppointments) {
            if (appt.getTime() == null) continue;
            
            LocalTime scheduledTime = appt.getTime().toLocalTime();
            // If scheduled time was more than 15 min ago and still CONFIRMED
            if (scheduledTime.isBefore(lateThreshold) && appt.getStatus() == AppointmentStatus.CONFIRMED) {
                appt.setStatus(AppointmentStatus.LATE);
                appt.setArrivedAt(LocalDateTime.now()); // Track when marked late
                appointmentRepository.save(appt);
                updated++;
                log.info("Appointment {} marked as LATE (was CONFIRMED at {})", appt.getId(), scheduledTime);
            }
        }
        
        if (updated > 0) {
            log.info("Late detection: {} appointments marked as LATE", updated);
        }
    }

    /**
     * Runs every 30 minutes to detect no-shows.
     * LATE appointments where scheduled time + 60 min has passed
     * are marked as NO_SHOW.
     */
    @Scheduled(fixedRate = 1_800_000) // 30 minutes
    @Transactional
    public void detectNoShowAppointments() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        
        // 60 minutes after scheduled time for no-show
        LocalTime noShowThreshold = now.minusMinutes(60);
        
        List<Appointment> lateAppointments = appointmentRepository.findByDateAndStatus(
                java.sql.Date.valueOf(today), AppointmentStatus.LATE);
        
        int updated = 0;
        for (Appointment appt : lateAppointments) {
            if (appt.getTime() == null) continue;
            
            LocalTime scheduledTime = appt.getTime().toLocalTime();
            // If scheduled time was more than 60 min ago and still LATE
            if (scheduledTime.isBefore(noShowThreshold) && appt.getStatus() == AppointmentStatus.LATE) {
                appt.setStatus(AppointmentStatus.NO_SHOW);
                appt.setNoShowAt(LocalDateTime.now());
                appointmentRepository.save(appt);
                updated++;
                log.info("Appointment {} marked as NO_SHOW (was LATE, scheduled at {})", appt.getId(), scheduledTime);
            }
        }
        
        if (updated > 0) {
            log.info("No-show detection: {} appointments marked as NO_SHOW", updated);
        }
    }

    /**
     * Runs daily at 6 AM to send next-day reminders for CONFIRMED appointments.
     */
    @Scheduled(cron = "0 0 6 * * *")
    @Transactional
    public void sendNextDayReminders() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Appointment> confirmedTomorrow = appointmentRepository.findByDateAndStatus(
                java.sql.Date.valueOf(tomorrow), AppointmentStatus.CONFIRMED);
        
        // In production, this would queue SMS/Email/In-App notifications
        log.info("Next-day reminders: {} appointments scheduled for {}", confirmedTomorrow.size(), tomorrow);
        for (Appointment appt : confirmedTomorrow) {
            // TODO: Send actual notification via notification service
            log.debug("Reminder queued for appointment {}", appt.getId());
        }
    }
}