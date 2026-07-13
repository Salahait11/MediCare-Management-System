package com.hms.projectSpringBoot.hospital.service;

import com.hms.projectSpringBoot.hospital.entity.Appointment;
import com.hms.projectSpringBoot.security.entity.User;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AppointmentReminderService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public Map<String, Object> buildReminderPayload(Appointment appointment) {
        Map<String, Object> payload = new LinkedHashMap<>();
        if (appointment == null) {
            payload.put("available", false);
            payload.put("message", "Appointment not found");
            return payload;
        }

        String patientName = resolvePatientName(appointment);
        String dateText = appointment.getDate() != null ? DATE_FORMAT.format(appointment.getDate().toLocalDate()) : "TBD";
        String timeText = appointment.getTime() != null ? TIME_FORMAT.format(appointment.getTime().toLocalTime()) : "TBD";
        String doctorName = appointment.getDoctor() != null ? appointment.getDoctor().getName() : "Atlas Health Clinic";
        String phone = appointment.getPhone() != null ? appointment.getPhone() : "";

        String sms = "Bonjour " + patientName + ", rappel de votre RDV le " + dateText + " à " + timeText + " avec " + doctorName + ". Merci de confirmer votre présence.";
        String whatsapp = "*Clinique Atlas Santé*\nBonjour " + patientName + ",\nRappel de votre RDV le " + dateText + " à " + timeText + " avec " + doctorName + ".\nMerci de confirmer votre présence.";

        payload.put("available", true);
        payload.put("channel", "local-provider");
        payload.put("sms", sms);
        payload.put("whatsapp", whatsapp);
        payload.put("phone", phone);
        payload.put("patient", patientName);
        payload.put("date", dateText);
        payload.put("time", timeText);
        payload.put("doctor", doctorName);
        return payload;
    }

    private static String resolvePatientName(Appointment appointment) {
        User requestedBy = appointment.getRequestedBy();
        if (requestedBy != null && requestedBy.getName() != null && !requestedBy.getName().isBlank()) {
            return requestedBy.getName();
        }
        if (appointment.getName() != null && !appointment.getName().isBlank()) {
            return appointment.getName();
        }
        return "patient";
    }
}