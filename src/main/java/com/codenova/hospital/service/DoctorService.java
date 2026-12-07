package com.codenova.hospital.service;

import com.codenova.hospital.model.Doctor;
import com.codenova.hospital.repository.DoctorRepository;

import java.io.IOException;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

public final class DoctorService {
    private final DoctorRepository repository;

    public DoctorService(DoctorRepository repository) {
        this.repository = repository;
    }

    public List<Doctor> getAll() throws IOException {
        return repository.findAll().stream().sorted(Comparator.comparing(Doctor::name,
                String.CASE_INSENSITIVE_ORDER)).toList();
    }

    public Doctor findById(String id) throws IOException {
        return repository.findAll().stream().filter(doctor -> doctor.id().equalsIgnoreCase(id.trim()))
                .findFirst().orElse(null);
    }

    public List<Doctor> filterBySpecialization(String specialization) throws IOException {
        if (specialization == null || specialization.equalsIgnoreCase("All")) {
            return getAll();
        }
        return getAll().stream().filter(doctor -> doctor.specialization().equalsIgnoreCase(specialization))
                .toList();
    }

    public void add(Doctor doctor) throws IOException {
        validate(doctor);
        List<Doctor> doctors = repository.findAll();
        if (doctors.stream().anyMatch(existing -> existing.id().equalsIgnoreCase(doctor.id()))) {
            throw new IllegalArgumentException("Doctor ID already exists.");
        }
        doctors.add(doctor);
        repository.saveAll(doctors);
    }

    public void update(String originalId, Doctor updated) throws IOException {
        validate(updated);
        List<Doctor> doctors = repository.findAll();
        int index = -1;
        for (int i = 0; i < doctors.size(); i++) {
            if (doctors.get(i).id().equalsIgnoreCase(originalId.trim())) {
                index = i;
            } else if (doctors.get(i).id().equalsIgnoreCase(updated.id())) {
                throw new IllegalArgumentException("Doctor ID already exists.");
            }
        }
        if (index < 0) {
            throw new IllegalArgumentException("Doctor was not found.");
        }
        doctors.set(index, updated);
        repository.saveAll(doctors);
    }

    public void delete(String id) throws IOException {
        List<Doctor> doctors = repository.findAll();
        if (!doctors.removeIf(doctor -> doctor.id().equalsIgnoreCase(id.trim()))) {
            throw new IllegalArgumentException("Doctor was not found.");
        }
        repository.saveAll(doctors);
    }

    private static void validate(Doctor doctor) {
        if (doctor.id().isBlank() || doctor.name().isBlank() || doctor.specialization().isBlank()
                || doctor.availableHours().isBlank()) {
            throw new IllegalArgumentException("All doctor fields are required.");
        }
        String[] times = doctor.availableHours().split("-", -1);
        if (times.length != 2) {
            throw new IllegalArgumentException("Availability must use HH:mm-HH:mm format.");
        }
        try {
            if (!LocalTime.parse(times[0].trim()).isBefore(LocalTime.parse(times[1].trim()))) {
                throw new IllegalArgumentException("Availability end time must be after start time.");
            }
        } catch (java.time.format.DateTimeParseException exception) {
            throw new IllegalArgumentException("Availability must use valid HH:mm-HH:mm times.");
        }
    }
}
