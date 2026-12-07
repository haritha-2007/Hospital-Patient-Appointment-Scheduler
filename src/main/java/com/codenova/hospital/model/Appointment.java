package com.codenova.hospital.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record Appointment(
        String id,
        String patientId,
        String patientName,
        String doctorId,
        String doctorName,
        LocalDate date,
        LocalTime time,
        AppointmentStatus status) {
}
