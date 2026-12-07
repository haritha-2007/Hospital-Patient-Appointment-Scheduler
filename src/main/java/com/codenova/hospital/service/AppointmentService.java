package com.codenova.hospital.service;

import com.codenova.hospital.model.Appointment;
import com.codenova.hospital.model.AppointmentStatus;
import com.codenova.hospital.model.Doctor;
import com.codenova.hospital.model.Patient;
import com.codenova.hospital.repository.AppointmentRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public final class AppointmentService {
    private final AppointmentRepository repository;
    private final PatientService patients;
    private final DoctorService doctors;

    public AppointmentService(AppointmentRepository repository, PatientService patients, DoctorService doctors) {
        this.repository = repository;
        this.patients = patients;
        this.doctors = doctors;
    }

    public List<Appointment> getAll() throws IOException {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(Appointment::date).thenComparing(Appointment::time)).toList();
    }

    public List<Appointment> getHistory() throws IOException {
        return getAll().stream().filter(appointment -> appointment.status() != AppointmentStatus.BOOKED).toList();
    }

    public List<Appointment> getUpcoming() throws IOException {
        return getAll().stream().filter(appointment -> appointment.status() == AppointmentStatus.BOOKED)
                .filter(appointment -> !appointment.date().atTime(appointment.time()).isBefore(
                        java.time.LocalDateTime.now()))
                .toList();
    }

    public void book(String patientId, String doctorId, LocalDate date, LocalTime time) throws IOException {
        Patient patient = patients.findById(patientId);
        Doctor doctor = doctors.findById(doctorId);
        if (patient == null) {
            throw new IllegalArgumentException("Select a registered patient.");
        }
        if (doctor == null) {
            throw new IllegalArgumentException("Select a registered doctor.");
        }
        validateDateTime(date, time);
        validateAvailability(doctor, time);
        List<Appointment> appointments = repository.findAll();
        if (hasConflict(appointments, doctorId, date, time, null)) {
            throw new IllegalArgumentException("This doctor's selected slot is unavailable. Choose another time.");
        }
        String appointmentId;
        boolean duplicateId;
        do {
            appointmentId = "APT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            duplicateId = false;
            for (Appointment existing : appointments) {
                if (existing.id().equalsIgnoreCase(appointmentId)) {
                    duplicateId = true;
                    break;
                }
            }
        } while (duplicateId);
        appointments.add(new Appointment(appointmentId,
                patient.id(), patient.name(), doctor.id(), doctor.name(), date, time, AppointmentStatus.BOOKED));
        repository.saveAll(appointments);
    }

    public void reschedule(String appointmentId, LocalDate date, LocalTime time) throws IOException {
        validateDateTime(date, time);
        List<Appointment> appointments = repository.findAll();
        int index = indexOf(appointments, appointmentId);
        if (index < 0 || appointments.get(index).status() != AppointmentStatus.BOOKED) {
            throw new IllegalArgumentException("Active appointment was not found.");
        }
        Appointment current = appointments.get(index);
        Doctor doctor = doctors.findById(current.doctorId());
        if (doctor == null) {
            throw new IllegalArgumentException("The assigned doctor is no longer available.");
        }
        validateAvailability(doctor, time);
        if (hasConflict(appointments, current.doctorId(), date, time, current.id())) {
            throw new IllegalArgumentException("This doctor's selected slot is unavailable. Choose another time.");
        }
        appointments.set(index, new Appointment(current.id(), current.patientId(), current.patientName(),
                current.doctorId(), current.doctorName(), date, time, current.status()));
        repository.saveAll(appointments);
    }

    public void cancel(String appointmentId) throws IOException {
        List<Appointment> appointments = repository.findAll();
        int index = indexOf(appointments, appointmentId);
        if (index < 0 || appointments.get(index).status() != AppointmentStatus.BOOKED) {
            throw new IllegalArgumentException("Active appointment was not found.");
        }
        Appointment current = appointments.get(index);
        appointments.set(index, new Appointment(current.id(), current.patientId(), current.patientName(),
                current.doctorId(), current.doctorName(), current.date(), current.time(),
                AppointmentStatus.CANCELLED));
        repository.saveAll(appointments);
    }

    public void complete(String appointmentId) throws IOException {
        List<Appointment> appointments = repository.findAll();
        int index = indexOf(appointments, appointmentId);
        if (index < 0 || appointments.get(index).status() != AppointmentStatus.BOOKED) {
            throw new IllegalArgumentException("Active appointment was not found.");
        }
        Appointment current = appointments.get(index);
        if (current.date().atTime(current.time()).isAfter(java.time.LocalDateTime.now())) {
            throw new IllegalArgumentException("A future appointment cannot be marked completed.");
        }
        appointments.set(index, new Appointment(current.id(), current.patientId(), current.patientName(),
                current.doctorId(), current.doctorName(), current.date(), current.time(),
                AppointmentStatus.COMPLETED));
        repository.saveAll(appointments);
    }

    public List<Appointment> byPatientOrDoctor(String query) throws IOException {
        String normalized = query.trim().toLowerCase();
        if (normalized.isEmpty()) {
            return getHistory();
        }
        return getHistory().stream().filter(appointment -> appointment.patientName().toLowerCase().contains(normalized)
                || appointment.patientId().toLowerCase().contains(normalized)
                || appointment.doctorName().toLowerCase().contains(normalized)
                || appointment.doctorId().toLowerCase().contains(normalized)).toList();
    }

    private static boolean hasConflict(List<Appointment> appointments, String doctorId,
            LocalDate date, LocalTime time, String ignoredAppointmentId) {
        return appointments.stream().anyMatch(appointment -> appointment.status() == AppointmentStatus.BOOKED
                && appointment.doctorId().equalsIgnoreCase(doctorId)
                && appointment.date().equals(date) && appointment.time().equals(time)
                && (ignoredAppointmentId == null || !appointment.id().equalsIgnoreCase(ignoredAppointmentId)));
    }

    private static int indexOf(List<Appointment> appointments, String id) {
        for (int i = 0; i < appointments.size(); i++) {
            if (appointments.get(i).id().equalsIgnoreCase(id.trim())) {
                return i;
            }
        }
        return -1;
    }

    private static void validateDateTime(LocalDate date, LocalTime time) {
        if (date == null || time == null) {
            throw new IllegalArgumentException("Appointment date and time are required.");
        }
        if (date.atTime(time).isBefore(java.time.LocalDateTime.now())) {
            throw new IllegalArgumentException("Appointments cannot be booked in the past.");
        }
    }

    private static void validateAvailability(Doctor doctor, LocalTime time) {
        String[] hours = doctor.availableHours().split("-");
        LocalTime start = LocalTime.parse(hours[0].trim());
        LocalTime end = LocalTime.parse(hours[1].trim());
        if (time.isBefore(start) || !time.isBefore(end)) {
            throw new IllegalArgumentException("Choose a time within the doctor's available hours ("
                    + doctor.availableHours() + ").");
        }
    }
}
