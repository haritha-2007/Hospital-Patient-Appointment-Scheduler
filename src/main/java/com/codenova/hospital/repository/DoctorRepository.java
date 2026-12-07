package com.codenova.hospital.repository;

import com.codenova.hospital.model.Doctor;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class DoctorRepository {
    private static final String HEADER = "id,name,specialization,availableHours";
    private final Path file;

    public DoctorRepository(Path dataDirectory) {
        file = dataDirectory.resolve("doctors.csv");
    }

    public List<Doctor> findAll() throws IOException {
        List<Doctor> doctors = new ArrayList<>();
        List<String> rows = CsvStore.readRows(file);
        for (int i = 0; i < rows.size(); i++) {
            if (i == 0 && rows.get(i).equals(HEADER)) {
                continue;
            }
            try {
                List<String> values = CsvStore.decode(rows.get(i));
                if (values.size() != 4) {
                    throw new IllegalArgumentException("Expected 4 columns.");
                }
                doctors.add(new Doctor(values.get(0), values.get(1), values.get(2), values.get(3)));
            } catch (RuntimeException exception) {
                System.err.println("Skipping invalid doctor row " + (i + 1) + " in " + file + ": "
                        + exception.getMessage());
            }
        }
        return doctors;
    }

    public void saveAll(List<Doctor> doctors) throws IOException {
        List<String> rows = new ArrayList<>();
        rows.add(HEADER);
        for (Doctor doctor : doctors) {
            rows.add(String.join(",", CsvStore.encode(doctor.id()), CsvStore.encode(doctor.name()),
                    CsvStore.encode(doctor.specialization()), CsvStore.encode(doctor.availableHours())));
        }
        CsvStore.writeRows(file, rows);
    }
}
