package com.codenova.hospital.util;

import com.codenova.hospital.model.Doctor;
import com.codenova.hospital.repository.AppointmentRepository;
import com.codenova.hospital.repository.DoctorRepository;
import com.codenova.hospital.repository.PatientRepository;
import com.codenova.hospital.service.AppointmentService;
import com.codenova.hospital.service.DoctorService;
import com.codenova.hospital.service.PatientService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class AppData {
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    private AppData(Path directory) throws IOException {
        Files.createDirectories(directory);
        PatientRepository patientRepository = new PatientRepository(directory);
        DoctorRepository doctorRepository = new DoctorRepository(directory);
        AppointmentRepository appointmentRepository = new AppointmentRepository(directory);
        patientService = new PatientService(patientRepository);
        doctorService = new DoctorService(doctorRepository);
        appointmentService = new AppointmentService(appointmentRepository, patientService, doctorService);
        seedDoctors(directory, doctorRepository);
    }

    public static AppData open(Path directory) throws IOException {
        return new AppData(directory);
    }

    public PatientService patients() {
        return patientService;
    }

    public DoctorService doctors() {
        return doctorService;
    }

    public AppointmentService appointments() {
        return appointmentService;
    }

    private static void seedDoctors(Path directory, DoctorRepository repository) throws IOException {
        if (Files.exists(directory.resolve("doctors.csv"))) {
            return;
        }
        repository.saveAll(List.of(
                new Doctor("D-1001", "Dr. Asha Mehta", "Cardiologist", "09:00-17:00"),
                new Doctor("D-1002", "Dr. Vikram Shah", "Dermatologist", "09:00-17:00"),
                new Doctor("D-1003", "Dr. Neha Rao", "Neurologist", "09:00-17:00"),
                new Doctor("D-1004", "Dr. Arjun Nair", "Pediatrician", "09:00-17:00"),
                new Doctor("D-1005", "Dr. Mira Joshi", "General Physician", "09:00-17:00")));
    }
}
