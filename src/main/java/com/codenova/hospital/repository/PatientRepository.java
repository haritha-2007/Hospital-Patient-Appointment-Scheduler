package com.codenova.hospital.repository;

import com.codenova.hospital.model.Patient;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class PatientRepository {
    private static final String HEADER = "id,name,age,gender,contactNumber";
    private final Path file;

    public PatientRepository(Path dataDirectory) {
        file = dataDirectory.resolve("patients.csv");
    }

    public List<Patient> findAll() throws IOException {
        List<Patient> patients = new ArrayList<>();
        List<String> rows = CsvStore.readRows(file);
        for (int i = 0; i < rows.size(); i++) {
            if (i == 0 && rows.get(i).equals(HEADER)) {
                continue;
            }
            try {
                List<String> values = CsvStore.decode(rows.get(i));
                if (values.size() != 5) {
                    throw new IllegalArgumentException("Expected 5 columns.");
                }
                patients.add(new Patient(values.get(0), values.get(1),
                        Integer.parseInt(values.get(2)), values.get(3), values.get(4)));
            } catch (RuntimeException exception) {
                System.err.println("Skipping invalid patient row " + (i + 1) + " in " + file + ": "
                        + exception.getMessage());
            }
        }
        return patients;
    }

    public void saveAll(List<Patient> patients) throws IOException {
        List<String> rows = new ArrayList<>();
        rows.add(HEADER);
        for (Patient patient : patients) {
            rows.add(String.join(",", CsvStore.encode(patient.id()), CsvStore.encode(patient.name()),
                    Integer.toString(patient.age()), CsvStore.encode(patient.gender()),
                    CsvStore.encode(patient.contactNumber())));
        }
        CsvStore.writeRows(file, rows);
    }
}
