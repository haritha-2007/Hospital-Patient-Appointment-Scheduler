package com.codenova.hospital;

import com.codenova.hospital.model.Appointment;
import com.codenova.hospital.model.AppointmentStatus;
import com.codenova.hospital.model.Doctor;
import com.codenova.hospital.model.Patient;
import com.codenova.hospital.repository.AppointmentRepository;
import com.codenova.hospital.repository.DoctorRepository;
import com.codenova.hospital.repository.PatientRepository;
import com.codenova.hospital.service.AppointmentService;
import com.codenova.hospital.service.DoctorService;
import com.codenova.hospital.service.PatientService;
import com.codenova.hospital.util.AppData;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public final class ApplicationTests {
    private int passed;

    public static void main(String[] args) throws Exception {
        new ApplicationTests().run();
    }

    private void run() throws Exception {
        Path directory = Files.createTempDirectory("codenova-hospital-tests-");
        PatientRepository patientRepository = new PatientRepository(directory);
        DoctorRepository doctorRepository = new DoctorRepository(directory);
        AppointmentRepository appointmentRepository = new AppointmentRepository(directory);
        PatientService patients = new PatientService(patientRepository);
        DoctorService doctors = new DoctorService(doctorRepository);
        AppointmentService appointments = new AppointmentService(appointmentRepository, patients, doctors);

        patients.register(new Patient("P-001", "Riya Sharma", 24, "Female", "+91 9876543210"));
        check(patients.findById("P-001") != null, "Patient registration");
        expectFailure(() -> patients.register(
                new Patient("P-001", "Duplicate", 24, "Female", "9876543210")), "Duplicate patient ID");
        expectFailure(() -> patients.register(
                new Patient("P-BAD", "Bad Contact", 24, "Female", "not-a-number")),
                "Invalid patient contact validation");
        check(new PatientRepository(directory.resolve("missing")).findAll().isEmpty(),
                "Missing CSV file loads as empty");
        doctors.add(new Doctor("D-001", "Dr. Test", "Cardiologist", "09:00-17:00"));
        expectFailure(() -> doctors.add(new Doctor("D-001", "Dr. Duplicate", "Neurologist", "09:00-17:00")),
                "Duplicate doctor ID");
        check(doctors.findById("D-001") != null, "Doctor registration");
        LocalDate future = LocalDate.now().plusDays(3);
        appointments.book("P-001", "D-001", future, LocalTime.of(10, 0));
        check(appointments.getAll().size() == 1, "Successful appointment booking");
        expectFailure(() -> appointments.book("P-001", "D-001", future, LocalTime.of(10, 0)),
                "Double-booking prevention");
        expectFailure(() -> appointments.book("P-001", "D-001", LocalDate.now().minusDays(1),
                LocalTime.of(10, 0)), "Past appointment prevention");
        Appointment booked = appointments.getAll().get(0);
        appointments.book("P-001", "D-001", future.plusDays(1), LocalTime.of(11, 0));
        expectFailure(() -> appointments.reschedule(booked.id(), future.plusDays(1), LocalTime.of(11, 0)),
                "Rescheduling conflict prevention");
        appointments.reschedule(booked.id(), future.plusDays(2), LocalTime.of(12, 0));
        check(appointments.getAll().stream().anyMatch(item -> item.id().equals(booked.id())
                && item.time().equals(LocalTime.of(12, 0))), "Appointment rescheduling");
        appointments.cancel(booked.id());
        check(appointments.getAll().stream().anyMatch(item -> item.id().equals(booked.id())
                && item.status() == AppointmentStatus.CANCELLED), "Appointment cancellation");
        appointments.book("P-001", "D-001", future.plusDays(2), LocalTime.of(12, 0));
        check(appointments.getAll().size() == 3, "Cancelled appointment slot can be booked again");
        check(new PatientRepository(directory).findAll().size() == 1, "Patient CSV save and load");
        check(new DoctorRepository(directory).findAll().size() == 1, "Doctor CSV save and load");
        check(new AppointmentRepository(directory).findAll().size() == 3, "Appointment CSV save and load");

        AppData restarted = AppData.open(directory);
        check(restarted.patients().getAll().size() == 1, "Patient persistence after restart");
        check(restarted.doctors().getAll().size() == 1, "Doctor persistence after restart");
        check(restarted.appointments().getAll().size() == 3, "Conflict records persist after restart");
        expectFailure(() -> restarted.appointments().book("P-001", "D-001",
                future.plusDays(2), LocalTime.of(12, 0)), "Conflict detection after restart");
        Appointment historical = new Appointment("APT-OLD", "P-001", "Riya Sharma", "D-001",
                "Dr. Test", LocalDate.now().minusDays(1), LocalTime.of(10, 0), AppointmentStatus.BOOKED);
        AppointmentRepository restartedRepository = new AppointmentRepository(directory);
        java.util.List<Appointment> withHistory = restartedRepository.findAll();
        withHistory.add(historical);
        restartedRepository.saveAll(withHistory);
        restarted.appointments().complete("APT-OLD");
        check(restarted.appointments().getHistory().stream()
                .anyMatch(item -> item.id().equals("APT-OLD")
                        && item.status() == AppointmentStatus.COMPLETED), "Appointment completion and history");

        Path corruptedDirectory = Files.createDirectory(directory.resolve("corrupted"));
        Path corruptedDoctorFile = corruptedDirectory.resolve("doctors.csv");
        Files.writeString(corruptedDoctorFile, "not,a,valid,doctor,row\n");
        AppData.open(corruptedDirectory);
        check(Files.readString(corruptedDoctorFile).equals("not,a,valid,doctor,row\n"),
                "Corrupted doctor file is preserved");
        Path emptyFileDirectory = Files.createDirectory(directory.resolve("empty"));
        Files.writeString(emptyFileDirectory.resolve("patients.csv"), "");
        check(new PatientRepository(emptyFileDirectory).findAll().isEmpty(), "Empty CSV file loads safely");
        System.out.println("Passed " + passed + " application tests.");
    }

    private void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("Failed: " + name);
        }
        passed++;
        System.out.println("PASS: " + name);
    }

    private void expectFailure(ThrowingAction action, String name) throws Exception {
        try {
            action.run();
            throw new AssertionError("Expected operation to fail: " + name);
        } catch (IllegalArgumentException expected) {
            passed++;
            System.out.println("PASS: " + name);
        }
    }

    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws Exception;
    }
}
