package com.codenova.hospital.ui;

import com.codenova.hospital.model.Appointment;
import com.codenova.hospital.model.AppointmentStatus;
import com.codenova.hospital.model.Doctor;
import com.codenova.hospital.model.Patient;
import com.codenova.hospital.service.AppointmentService;
import com.codenova.hospital.service.DoctorService;
import com.codenova.hospital.service.PatientService;
import com.codenova.hospital.util.AppData;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Dashboard extends JFrame {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("hh:mm a");
    private final AppData data;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final Map<String, JButton> navigationButtons = new LinkedHashMap<>();
    private String selectedNavigationKey = "dashboard";
    private final DefaultTableModel patientModel = model("Patient ID", "Name", "Age", "Gender", "Contact");
    private final DefaultTableModel doctorModel = model("Doctor ID", "Name", "Specialization", "Availability");
    private final DefaultTableModel appointmentModel = model(
            "Appointment ID", "Patient", "Doctor", "Date", "Time", "Status");
    private final DefaultTableModel historyModel = model(
            "Appointment ID", "Patient", "Doctor", "Date", "Time", "Status");
    private final JTextField patientSearch = new JTextField(15);
    private final JTextField doctorSearch = new JTextField(15);
    private final JTextField appointmentSearch = new JTextField(12);
    private final JTextField historySearch = new JTextField(15);
    private final JComboBox<String> specializationFilter = new JComboBox<>(
            new String[]{"All", "Cardiologist", "Dermatologist", "Neurologist", "Pediatrician", "General Physician"});
    private final JComboBox<Patient> patientPicker = new JComboBox<>();
    private final JComboBox<Doctor> doctorPicker = new JComboBox<>();
    private final JTextField appointmentDate = new JTextField(11);
    private final JTextField appointmentTime = new JTextField(8);
    private final JLabel dashboardPatients = new JLabel("0");
    private final JLabel dashboardDoctors = new JLabel("0");
    private final JLabel dashboardToday = new JLabel("0");
    private final JLabel dashboardUpcoming = new JLabel("0");
    private JTable patientsTable;
    private JTable doctorsTable;
    private JTable appointmentsTable;
    private JTable historyTable;

    public Dashboard(AppData data) {
        super("CarePoint | Hospital Scheduler");
        this.data = data;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1280, 820);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BACKGROUND);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildContent(), BorderLayout.CENTER);
        refreshAll();
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.NAVY);
        sidebar.setPreferredSize(new Dimension(228, 0));
        sidebar.setLayout(new BorderLayout());
        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        brand.setBorder(BorderFactory.createEmptyBorder(25, 20, 24, 14));
        JLabel icon = new JLabel("✚");
        icon.setForeground(new Color(128, 190, 255));
        icon.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 26));
        icon.setHorizontalAlignment(SwingConstants.CENTER);
        icon.setPreferredSize(new Dimension(32, 38));
        JLabel name = new JLabel("<html><div style='color:#FFFFFF;font-size:17px;font-weight:bold'>CarePoint</div>"
                + "<div style='color:#D6E6FA;font-size:9px;font-weight:bold;letter-spacing:1px'>HOSPITAL MANAGEMENT</div></html>");
        name.setForeground(Color.WHITE);
        name.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        brand.add(icon, BorderLayout.WEST);
        brand.add(name, BorderLayout.CENTER);
        sidebar.add(brand, BorderLayout.NORTH);
        JPanel navigation = new JPanel();
        navigation.setOpaque(false);
        navigation.setBorder(BorderFactory.createEmptyBorder(4, 12, 0, 12));
        navigation.setLayout(new javax.swing.BoxLayout(navigation, javax.swing.BoxLayout.Y_AXIS));
        addNav(navigation, "Overview", "dashboard");
        addNav(navigation, "Patients", "patients");
        addNav(navigation, "Doctors", "doctors");
        addNav(navigation, "Appointments", "appointments");
        addNav(navigation, "Appointment History", "history");
        sidebar.add(navigation, BorderLayout.CENTER);
        JLabel footer = new JLabel("<html><div style='padding:14px'>Local records<br>Saved on this device</div></html>");
        footer.setForeground(new Color(180, 196, 218));
        footer.setFont(Theme.BODY);
        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNav(JPanel panel, String label, String key) {
        JButton button = new JButton(label);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(34, 62, 99));
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFont(Theme.BODY);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 8));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setPreferredSize(new Dimension(204, 44));
        button.setMinimumSize(new Dimension(204, 44));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.addActionListener(event -> showPage(key));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent event) {
                if (!key.equals(selectedNavigationKey)) {
                    button.setOpaque(true);
                    button.setContentAreaFilled(true);
                    button.setBackground(new Color(43, 76, 119));
                }
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent event) {
                updateNavigationStyles();
            }
        });
        navigationButtons.put(key, button);
        panel.add(button);
        panel.add(javax.swing.Box.createVerticalStrut(5));
        updateNavigationStyles();
    }

    private JPanel buildContent() {
        content.setBackground(Theme.BACKGROUND);
        content.add(buildDashboardPage(), "dashboard");
        content.add(buildPatientPage(), "patients");
        content.add(buildDoctorPage(), "doctors");
        content.add(buildAppointmentPage(), "appointments");
        content.add(buildHistoryPage(), "history");
        return content;
    }

    private JPanel buildDashboardPage() {
        JPanel page = page("Hospital overview", "A clear view of today's patient care and scheduling.");
        JPanel cards = new JPanel(new java.awt.GridLayout(1, 4, 15, 0));
        cards.setOpaque(false);
        cards.setBorder(BorderFactory.createEmptyBorder(5, 0, 22, 0));
        cards.add(statCard("Registered patients", dashboardPatients, new Color(231, 241, 255)));
        cards.add(statCard("Medical professionals", dashboardDoctors, new Color(232, 247, 241)));
        cards.add(statCard("Today's appointments", dashboardToday, new Color(255, 246, 226)));
        cards.add(statCard("Upcoming appointments", dashboardUpcoming, new Color(243, 237, 255)));
        page.add(cards, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        JPanel quick = panelCard();
        quick.setLayout(new BorderLayout(10, 10));
        quick.add(sectionTitle("Quick actions"), BorderLayout.NORTH);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 3));
        actions.setOpaque(false);
        actions.add(primaryButton("Register a patient", () -> showPage("patients")));
        actions.add(primaryButton("Book an appointment", () -> showPage("appointments")));
        actions.add(secondaryButton("Browse doctor directory", () -> showPage("doctors")));
        quick.add(actions, BorderLayout.CENTER);
        center.add(quick, BorderLayout.NORTH);
        JPanel note = panelCard();
        note.setLayout(new BorderLayout(8, 8));
        note.add(sectionTitle("Scheduling at a glance"), BorderLayout.NORTH);
        JLabel info = new JLabel("<html><div style='width:640px;line-height:1.55'>Appointments are checked against the selected doctor's availability and existing active bookings. "
                + "Cancelled appointments release their time slot. All records are stored locally in CSV files.</div></html>");
        info.setForeground(Theme.MUTED);
        note.add(info, BorderLayout.CENTER);
        center.add(note, BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildPatientPage() {
        JPanel page = page("Patient management", "Register, search and maintain patient records.");
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.add(new JLabel("Search ID or name"));
        toolbar.add(patientSearch);
        toolbar.add(secondaryButton("Search", this::refreshPatients));
        toolbar.add(secondaryButton("Clear", () -> {
            patientSearch.setText("");
            refreshPatients();
        }));
        toolbar.add(primaryButton("＋ Add patient", () -> patientDialog(null)));
        JPanel body = panelCard();
        body.setLayout(new BorderLayout(0, 12));
        body.add(toolbar, BorderLayout.NORTH);
        patientsTable = createTable(patientModel);
        body.add(new JScrollPane(patientsTable), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(secondaryButton("Edit selected", this::editPatient));
        actions.add(dangerButton("Delete selected", this::deletePatient));
        body.add(actions, BorderLayout.SOUTH);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildDoctorPage() {
        JPanel page = page("Doctor directory", "Find clinicians by name or specialty and manage their availability.");
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.add(new JLabel("Search"));
        toolbar.add(doctorSearch);
        toolbar.add(new JLabel("Specialization"));
        toolbar.add(specializationFilter);
        toolbar.add(secondaryButton("Apply", this::refreshDoctors));
        toolbar.add(primaryButton("＋ Add doctor", () -> doctorDialog(null)));
        JPanel body = panelCard();
        body.setLayout(new BorderLayout(0, 12));
        body.add(toolbar, BorderLayout.NORTH);
        doctorsTable = createTable(doctorModel);
        body.add(new JScrollPane(doctorsTable), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(secondaryButton("Edit selected", this::editDoctor));
        actions.add(dangerButton("Delete selected", this::deleteDoctor));
        body.add(actions, BorderLayout.SOUTH);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildAppointmentPage() {
        JPanel page = page("Appointment scheduling", "Book and manage appointments with live availability checks.");
        JPanel booking = panelCard();
        booking.setLayout(new BorderLayout(10, 12));
        booking.add(sectionTitle("Book a new appointment"), BorderLayout.NORTH);
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        patientPicker.setPreferredSize(new Dimension(220, 32));
        doctorPicker.setPreferredSize(new Dimension(220, 32));
        appointmentDate.setText(LocalDate.now().plusDays(1).toString());
        appointmentTime.setText("09:00");
        addFormRow(form, 0, "Patient", patientPicker);
        addFormRow(form, 1, "Doctor", doctorPicker);
        addFormRow(form, 2, "Date (yyyy-MM-dd)", appointmentDate);
        addFormRow(form, 3, "Time (HH:mm)", appointmentTime);
        booking.add(form, BorderLayout.CENTER);
        booking.add(primaryButton("Book appointment", this::bookAppointment), BorderLayout.EAST);
        JPanel body = panelCard();
        body.setLayout(new BorderLayout(0, 12));
        JPanel appointmentHeading = new JPanel(new BorderLayout(0, 8));
        appointmentHeading.setOpaque(false);
        appointmentHeading.add(sectionTitle("All appointments"), BorderLayout.NORTH);
        JPanel appointmentToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        appointmentToolbar.setOpaque(false);
        appointmentToolbar.add(new JLabel("Search"));
        appointmentToolbar.add(appointmentSearch);
        appointmentToolbar.add(secondaryButton("Apply", this::refreshAppointments));
        appointmentToolbar.add(secondaryButton("Clear", () -> {
            appointmentSearch.setText("");
            refreshAppointments();
        }));
        appointmentHeading.add(appointmentToolbar, BorderLayout.CENTER);
        body.add(appointmentHeading, BorderLayout.NORTH);
        appointmentsTable = createTable(appointmentModel);
        body.add(new JScrollPane(appointmentsTable), BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(secondaryButton("Mark completed", this::completeAppointment));
        actions.add(secondaryButton("Reschedule selected", this::rescheduleAppointment));
        actions.add(dangerButton("Cancel selected", this::cancelAppointment));
        body.add(actions, BorderLayout.SOUTH);
        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setOpaque(false);
        wrapper.add(booking, BorderLayout.NORTH);
        wrapper.add(body, BorderLayout.CENTER);
        page.add(wrapper, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildHistoryPage() {
        JPanel page = page("Appointment history", "Review completed and cancelled appointments.");
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.add(new JLabel("Search patient or doctor"));
        toolbar.add(historySearch);
        toolbar.add(secondaryButton("Search", this::refreshHistory));
        toolbar.add(secondaryButton("Clear", () -> {
            historySearch.setText("");
            refreshHistory();
        }));
        JPanel body = panelCard();
        body.setLayout(new BorderLayout(0, 12));
        body.add(toolbar, BorderLayout.NORTH);
        historyTable = createTable(historyModel);
        body.add(new JScrollPane(historyTable), BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel page(String title, String subtitle) {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(Theme.BACKGROUND);
        page.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));
        JPanel heading = new JPanel(new BorderLayout(0, 4));
        heading.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.TITLE);
        titleLabel.setForeground(Theme.TEXT);
        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.BODY);
        subtitleLabel.setForeground(Theme.MUTED);
        heading.add(titleLabel, BorderLayout.NORTH);
        heading.add(subtitleLabel, BorderLayout.CENTER);
        page.add(heading, BorderLayout.NORTH);
        return page;
    }

    private JPanel panelCard() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        return panel;
    }

    private JPanel statCard(String title, JLabel value, Color tint) {
        JPanel card = panelCard();
        card.setLayout(new BorderLayout(0, 12));
        value.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 28));
        value.setForeground(Theme.TEXT);
        JPanel stripe = new JPanel();
        stripe.setBackground(tint);
        stripe.setPreferredSize(new Dimension(6, 10));
        card.add(stripe, BorderLayout.WEST);
        JPanel content = new JPanel(new BorderLayout(0, 7));
        content.setOpaque(false);
        JLabel caption = new JLabel(title);
        caption.setForeground(Theme.MUTED);
        caption.setFont(Theme.BODY);
        content.add(caption, BorderLayout.NORTH);
        content.add(value, BorderLayout.CENTER);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JLabel sectionTitle(String text) {
        JLabel title = new JLabel(text);
        title.setFont(Theme.BOLD);
        title.setForeground(Theme.TEXT);
        return title;
    }

    private JButton primaryButton(String text, Runnable action) {
        return button(text, Theme.BLUE, Color.WHITE, action);
    }

    private JButton secondaryButton(String text, Runnable action) {
        JButton button = button(text, new Color(239, 244, 250), Theme.TEXT, action);
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        return button;
    }

    private JButton dangerButton(String text, Runnable action) {
        return button(text, new Color(255, 240, 240), new Color(177, 52, 52), action);
    }

    private JButton button(String text, Color background, Color foreground, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(Theme.BOLD);
        button.setForeground(foreground);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 13, 8, 13));
        button.addActionListener(event -> action.run());
        return button;
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setFont(Theme.BODY);
        table.setForeground(Theme.TEXT);
        table.setGridColor(Theme.BORDER);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(Theme.BOLD);
        table.getTableHeader().setBackground(new Color(246, 249, 253));
        table.setFillsViewportHeight(true);
        return table;
    }

    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private static void addFormRow(JPanel form, int row, String label, Component field) {
        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = row;
        left.anchor = GridBagConstraints.WEST;
        left.insets = new Insets(5, 0, 5, 14);
        JLabel caption = new JLabel(label);
        caption.setFont(Theme.BODY);
        caption.setForeground(Theme.MUTED);
        form.add(caption, left);
        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = row;
        right.weightx = 1;
        right.fill = GridBagConstraints.HORIZONTAL;
        right.insets = new Insets(5, 0, 5, 0);
        form.add(field, right);
    }

    private void showPage(String key) {
        cardLayout.show(content, key);
        selectedNavigationKey = key;
        updateNavigationStyles();
        refreshAll();
    }

    private void updateNavigationStyles() {
        for (Map.Entry<String, JButton> entry : navigationButtons.entrySet()) {
            JButton button = entry.getValue();
            boolean selected = entry.getKey().equals(selectedNavigationKey);
            button.setOpaque(selected);
            button.setContentAreaFilled(selected);
            button.setBackground(selected ? new Color(180, 218, 255) : new Color(34, 62, 99));
            button.setForeground(selected ? Theme.NAVY : Color.WHITE);
            button.setFont(selected ? Theme.BOLD : Theme.BODY);
        }
    }

    private void refreshAll() {
        safely(() -> {
            List<Patient> patients = data.patients().getAll();
            List<Doctor> doctors = data.doctors().getAll();
            List<Appointment> appointments = data.appointments().getAll();
            dashboardPatients.setText(Integer.toString(patients.size()));
            dashboardDoctors.setText(Integer.toString(doctors.size()));
            dashboardToday.setText(Long.toString(appointments.stream()
                    .filter(item -> item.status() == AppointmentStatus.BOOKED)
                    .filter(item -> item.date().equals(LocalDate.now())).count()));
            dashboardUpcoming.setText(Integer.toString(data.appointments().getUpcoming().size()));
            reloadPickers(patients, doctors);
            refreshPatients();
            refreshDoctors();
            refreshAppointments();
            refreshHistory();
        });
    }

    private void reloadPickers(List<Patient> patients, List<Doctor> doctors) {
        Object patientSelection = patientPicker.getSelectedItem();
        Object doctorSelection = doctorPicker.getSelectedItem();
        patientPicker.removeAllItems();
        doctorPicker.removeAllItems();
        patients.forEach(patientPicker::addItem);
        doctors.forEach(doctorPicker::addItem);
        restoreSelection(patientPicker, patientSelection);
        restoreSelection(doctorPicker, doctorSelection);
    }

    private static <T> void restoreSelection(JComboBox<T> combo, Object previous) {
        if (previous == null) {
            return;
        }
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).equals(previous)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void refreshPatients() {
        safely(() -> {
            String query = patientSearch.getText().trim().toLowerCase();
            patientModel.setRowCount(0);
            for (Patient patient : data.patients().getAll()) {
                if (patient.id().toLowerCase().contains(query) || patient.name().toLowerCase().contains(query)) {
                    patientModel.addRow(new Object[]{patient.id(), patient.name(), patient.age(),
                            patient.gender(), patient.contactNumber()});
                }
            }
        });
    }

    private void refreshDoctors() {
        safely(() -> {
            String query = doctorSearch.getText().trim().toLowerCase();
            String specialization = (String) specializationFilter.getSelectedItem();
            doctorModel.setRowCount(0);
            for (Doctor doctor : data.doctors().filterBySpecialization(specialization)) {
                if (doctor.id().toLowerCase().contains(query) || doctor.name().toLowerCase().contains(query)
                        || doctor.specialization().toLowerCase().contains(query)) {
                    doctorModel.addRow(new Object[]{doctor.id(), doctor.name(), doctor.specialization(),
                            doctor.availableHours()});
                }
            }
        });
    }

    private void refreshAppointments() {
        safely(() -> {
            String query = appointmentSearch.getText().trim().toLowerCase();
            appointmentModel.setRowCount(0);
            for (Appointment appointment : data.appointments().getAll()) {
                if (!appointment.id().toLowerCase().contains(query)
                        && !appointment.patientName().toLowerCase().contains(query)
                        && !appointment.doctorName().toLowerCase().contains(query)
                        && !appointment.status().name().toLowerCase().contains(query)) {
                    continue;
                }
                appointmentModel.addRow(new Object[]{appointment.id(), appointment.patientName(),
                        appointment.doctorName(), appointment.date().format(DATE_FORMAT),
                        appointment.time().format(TIME_FORMAT), appointment.status()});
            }
        });
    }

    private void refreshHistory() {
        safely(() -> {
            historyModel.setRowCount(0);
            for (Appointment appointment : data.appointments().byPatientOrDoctor(historySearch.getText())) {
                historyModel.addRow(new Object[]{appointment.id(), appointment.patientName(),
                        appointment.doctorName(), appointment.date().format(DATE_FORMAT),
                        appointment.time().format(TIME_FORMAT), appointment.status()});
            }
        });
    }

    private void patientDialog(Patient existing) {
        JTextField id = new JTextField(existing == null ? "" : existing.id(), 18);
        JTextField name = new JTextField(existing == null ? "" : existing.name(), 18);
        JTextField age = new JTextField(existing == null ? "" : Integer.toString(existing.age()), 18);
        JComboBox<String> gender = new JComboBox<>(new String[]{"Female", "Male", "Non-binary", "Prefer not to say"});
        JTextField contact = new JTextField(existing == null ? "" : existing.contactNumber(), 18);
        if (existing != null) {
            gender.setSelectedItem(existing.gender());
        }
        JPanel form = formPanel("Patient ID", id, "Full name", name, "Age", age, "Gender", gender,
                "Contact number", contact);
        if (JOptionPane.showConfirmDialog(this, form, existing == null ? "Register patient" : "Edit patient",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Patient patient = new Patient(id.getText().trim(), name.getText().trim(),
                    Integer.parseInt(age.getText().trim()), (String) gender.getSelectedItem(),
                    contact.getText().trim());
            if (existing == null) {
                data.patients().register(patient);
            } else {
                data.patients().update(existing.id(), patient);
            }
            refreshAll();
            success(existing == null ? "Patient registered." : "Patient details updated.");
        } catch (NumberFormatException exception) {
            error("Age must be a whole number.");
        } catch (Exception exception) {
            error(exception.getMessage());
        }
    }

    private void doctorDialog(Doctor existing) {
        JTextField id = new JTextField(existing == null ? "" : existing.id(), 18);
        JTextField name = new JTextField(existing == null ? "" : existing.name(), 18);
        JComboBox<String> specialization = new JComboBox<>(new String[]{"Cardiologist", "Dermatologist",
                "Neurologist", "Pediatrician", "General Physician"});
        JTextField hours = new JTextField(existing == null ? "09:00-17:00" : existing.availableHours(), 18);
        if (existing != null) {
            specialization.setSelectedItem(existing.specialization());
        }
        JPanel form = formPanel("Doctor ID", id, "Full name", name, "Specialization", specialization,
                "Available hours (HH:mm-HH:mm)", hours);
        if (JOptionPane.showConfirmDialog(this, form, existing == null ? "Add doctor" : "Edit doctor",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Doctor doctor = new Doctor(id.getText().trim(), name.getText().trim(),
                    (String) specialization.getSelectedItem(), hours.getText().trim());
            if (existing == null) {
                data.doctors().add(doctor);
            } else {
                data.doctors().update(existing.id(), doctor);
            }
            refreshAll();
            success(existing == null ? "Doctor added." : "Doctor details updated.");
        } catch (Exception exception) {
            error(exception.getMessage());
        }
    }

    private void editPatient() {
        int row = selectedRow(patientsTable);
        if (row < 0) {
            return;
        }
        safely(() -> {
            Patient patient = data.patients().findById(patientModel.getValueAt(row, 0).toString());
            if (patient != null) {
                patientDialog(patient);
            }
        });
    }

    private void deletePatient() {
        int row = selectedRow(patientsTable);
        if (row < 0) {
            return;
        }
        String id = patientModel.getValueAt(row, 0).toString();
        if (confirm("Delete patient " + id + "?")) {
            operation(() -> data.patients().delete(id), "Patient deleted.");
        }
    }

    private void editDoctor() {
        int row = selectedRow(doctorsTable);
        if (row < 0) {
            return;
        }
        safely(() -> {
            Doctor doctor = data.doctors().findById(doctorModel.getValueAt(row, 0).toString());
            if (doctor != null) {
                doctorDialog(doctor);
            }
        });
    }

    private void deleteDoctor() {
        int row = selectedRow(doctorsTable);
        if (row < 0) {
            return;
        }
        String id = doctorModel.getValueAt(row, 0).toString();
        if (confirm("Delete doctor " + id + "?")) {
            operation(() -> data.doctors().delete(id), "Doctor deleted.");
        }
    }

    private void bookAppointment() {
        Patient patient = (Patient) patientPicker.getSelectedItem();
        Doctor doctor = (Doctor) doctorPicker.getSelectedItem();
        if (patient == null || doctor == null) {
            error("Register at least one patient and select a doctor before booking.");
            return;
        }
        try {
            LocalDate date = LocalDate.parse(appointmentDate.getText().trim());
            LocalTime time = LocalTime.parse(appointmentTime.getText().trim());
            data.appointments().book(patient.id(), doctor.id(), date, time);
            refreshAll();
            success("Appointment booked successfully.");
        } catch (Exception exception) {
            error("Could not book appointment: " + exception.getMessage());
        }
    }

    private void rescheduleAppointment() {
        int row = selectedRow(appointmentsTable);
        if (row < 0) {
            return;
        }
        String id = appointmentModel.getValueAt(row, 0).toString();
        JTextField date = new JTextField(LocalDate.parse(
                appointmentModel.getValueAt(row, 3).toString(), DATE_FORMAT).toString(), 12);
        JTextField time = new JTextField(LocalTime.parse(
                appointmentModel.getValueAt(row, 4).toString(), TIME_FORMAT).toString(), 10);
        JPanel form = formPanel("New date (yyyy-MM-dd)", date, "New time (HH:mm)", time);
        if (JOptionPane.showConfirmDialog(this, form, "Reschedule appointment",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            data.appointments().reschedule(id, LocalDate.parse(date.getText().trim()),
                    LocalTime.parse(time.getText().trim()));
            refreshAll();
            success("Appointment rescheduled.");
        } catch (Exception exception) {
            error("Could not reschedule appointment: " + exception.getMessage());
        }
    }

    private void cancelAppointment() {
        int row = selectedRow(appointmentsTable);
        if (row < 0) {
            return;
        }
        String id = appointmentModel.getValueAt(row, 0).toString();
        if (confirm("Cancel appointment " + id + "?")) {
            operation(() -> data.appointments().cancel(id), "Appointment cancelled. Its time slot is now available.");
        }
    }

    private void completeAppointment() {
        int row = selectedRow(appointmentsTable);
        if (row < 0) {
            return;
        }
        String id = appointmentModel.getValueAt(row, 0).toString();
        operation(() -> data.appointments().complete(id), "Appointment marked completed.");
    }

    private static JPanel formPanel(Object... pairs) {
        JPanel form = new JPanel(new GridBagLayout());
        for (int i = 0; i < pairs.length; i += 2) {
            addFormRow(form, i / 2, pairs[i].toString(), (Component) pairs[i + 1]);
        }
        return form;
    }

    private int selectedRow(JTable table) {
        int row = table == null ? -1 : table.getSelectedRow();
        if (row < 0) {
            error("Select a record from the table first.");
        }
        return row;
    }

    private boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirm action",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private void operation(IoAction action, String message) {
        try {
            action.run();
            refreshAll();
            success(message);
        } catch (Exception exception) {
            error(exception.getMessage());
        }
    }

    private void safely(IoAction action) {
        try {
            action.run();
        } catch (Exception exception) {
            error("Unable to load records: " + exception.getMessage());
        }
    }

    private void success(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String message) {
        JOptionPane.showMessageDialog(this, message == null ? "An unexpected error occurred." : message,
                "Unable to complete action", JOptionPane.ERROR_MESSAGE);
    }

    @FunctionalInterface
    private interface IoAction {
        void run() throws IOException;
    }

    public static void launch(AppData data) {
        SwingUtilities.invokeLater(() -> new Dashboard(data).setVisible(true));
    }
}
