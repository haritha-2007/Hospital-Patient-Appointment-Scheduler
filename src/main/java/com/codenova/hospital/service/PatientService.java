package com.codenova.hospital.service;

import com.codenova.hospital.model.Patient;
import com.codenova.hospital.repository.PatientRepository;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

public final class PatientService {
    private static final Pattern CONTACT_PATTERN = Pattern.compile("[+()0-9 .-]{7,20}");
    private final PatientRepository repository;

    public PatientService(PatientRepository repository) {
        this.repository = repository;
    }

    public List<Patient> getAll() throws IOException {
        return repository.findAll().stream().sorted(Comparator.comparing(Patient::name,
                String.CASE_INSENSITIVE_ORDER)).toList();
    }

    public Patient findById(String id) throws IOException {
        return repository.findAll().stream().filter(patient -> patient.id().equalsIgnoreCase(id.trim()))
                .findFirst().orElse(null);
    }

    public void register(Patient patient) throws IOException {
        validate(patient);
        List<Patient> patients = repository.findAll();
        if (patients.stream().anyMatch(existing -> existing.id().equalsIgnoreCase(patient.id()))) {
            throw new IllegalArgumentException("Patient ID already exists.");
        }
        patients.add(patient);
        repository.saveAll(patients);
    }

    public void update(String originalId, Patient updated) throws IOException {
        validate(updated);
        List<Patient> patients = repository.findAll();
        int index = indexOf(patients, originalId);
        if (index < 0) {
            throw new IllegalArgumentException("Patient was not found.");
        }
        for (int i = 0; i < patients.size(); i++) {
            if (i != index && patients.get(i).id().equalsIgnoreCase(updated.id())) {
                throw new IllegalArgumentException("Patient ID already exists.");
            }
        }
        patients.set(index, updated);
        repository.saveAll(patients);
    }

    public void delete(String id) throws IOException {
        List<Patient> patients = repository.findAll();
        if (!patients.removeIf(patient -> patient.id().equalsIgnoreCase(id.trim()))) {
            throw new IllegalArgumentException("Patient was not found.");
        }
        repository.saveAll(patients);
    }

    private static int indexOf(List<Patient> patients, String id) {
        for (int i = 0; i < patients.size(); i++) {
            if (patients.get(i).id().equalsIgnoreCase(id.trim())) {
                return i;
            }
        }
        return -1;
    }

    private static void validate(Patient patient) {
        if (patient.id().isBlank() || patient.name().isBlank() || patient.gender().isBlank()
                || patient.contactNumber().isBlank()) {
            throw new IllegalArgumentException("All patient fields are required.");
        }
        if (patient.age() < 0 || patient.age() > 130) {
            throw new IllegalArgumentException("Age must be between 0 and 130.");
        }
        if (!CONTACT_PATTERN.matcher(patient.contactNumber().trim()).matches()
                || patient.contactNumber().replaceAll("\\D", "").length() < 7) {
            throw new IllegalArgumentException("Enter a valid contact number (at least 7 digits).");
        }
    }
}
