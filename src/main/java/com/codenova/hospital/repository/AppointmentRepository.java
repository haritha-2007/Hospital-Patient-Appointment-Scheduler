package com.codenova.hospital.repository;

import com.codenova.hospital.model.Appointment;
import com.codenova.hospital.model.AppointmentStatus;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public final class AppointmentRepository {
    private static final String HEADER = "id,patientId,patientName,doctorId,doctorName,date,time,status";
    private final Path file;

    public AppointmentRepository(Path dataDirectory) {
        file = dataDirectory.resolve("appointments.csv");
    }

    public List<Appointment> findAll() throws IOException {
        List<Appointment> appointments = new ArrayList<>();
        List<String> rows = CsvStore.readRows(file);
        for (int i = 0; i < rows.size(); i++) {
            if (i == 0 && rows.get(i).equals(HEADER)) {
                continue;
            }
            try {
                List<String> values = CsvStore.decode(rows.get(i));
                if (values.size() != 8) {
                    throw new IllegalArgumentException("Expected 8 columns.");
                }
                appointments.add(new Appointment(values.get(0), values.get(1), values.get(2),
                        values.get(3), values.get(4), LocalDate.parse(values.get(5)),
                        LocalTime.parse(values.get(6)), AppointmentStatus.valueOf(values.get(7))));
            } catch (RuntimeException exception) {
                System.err.println("Skipping invalid appointment row " + (i + 1) + " in " + file + ": "
                        + exception.getMessage());
            }
        }
        return appointments;
    }

    public void saveAll(List<Appointment> appointments) throws IOException {
        List<String> rows = new ArrayList<>();
        rows.add(HEADER);
        for (Appointment appointment : appointments) {
            rows.add(String.join(",", CsvStore.encode(appointment.id()), CsvStore.encode(appointment.patientId()),
                    CsvStore.encode(appointment.patientName()), CsvStore.encode(appointment.doctorId()),
                    CsvStore.encode(appointment.doctorName()), appointment.date().toString(),
                    appointment.time().toString(), appointment.status().name()));
        }
        CsvStore.writeRows(file, rows);
    }
}
