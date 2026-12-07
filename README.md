# CarePoint — Hospital Patient & Appointment Scheduler

CarePoint is a standalone Java desktop application for maintaining patient and doctor directories and scheduling hospital appointments. It uses Java Swing for its interface and stores records locally as CSV files; no network connection, paid service, or external library is required.

## Objectives

- Provide a straightforward workflow for patient registration and doctor directory management.
- Schedule appointments while enforcing doctor availability and preventing active double bookings.
- Keep records on the local computer across application restarts.
- Demonstrate object-oriented design, Java collections, date/time APIs, Swing, and NIO.2 file handling.

## Features

- **Dashboard:** patient and doctor totals, today's bookings, upcoming appointments, and shortcuts.
- **Patients:** register, view, search, edit, and delete records, with ID, age, and contact validation.
- **Doctors:** add, view, search, filter by specialization, edit, and delete records; availability hours are shown.
- **Appointments:** book, search, view, reschedule, cancel, and mark past appointments completed; select registered patients/doctors and use date/time inputs.
- **History:** search completed and cancelled appointments by patient or doctor.
- **Scheduling rules:** active appointments occupy a doctor's exact date/time; cancelled appointments do not.
- Sample directory entries are added for Cardiologist, Dermatologist, Neurologist, Pediatrician, and General Physician when the doctor file is first created.

## Technologies and Java concepts

- Java 17 language/API target, Java Swing and AWT.
- Java records model immutable patient, doctor, and appointment data.
- Collections and streams support filtering, sorting, and conflict lookup.
- `LocalDate`, `LocalTime`, and `LocalDateTime` represent and validate appointment dates and times.
- NIO.2 `Path`, `Files`, and atomic file moves handle local CSV persistence.
- Swing components, layouts, tables, dialogs, listeners, and `CardLayout` compose the desktop UI.

## Project structure

```text
src/
├── main/java/com/codenova/hospital/
│   ├── Main.java
│   ├── model/       Patient, Doctor, Appointment, AppointmentStatus
│   ├── repository/  CSV storage repositories
│   ├── service/     Validation, directory operations, scheduling rules
│   ├── ui/          Dashboard, Swing styles
│   └── util/        Application data setup
└── test/java/com/codenova/hospital/
    └── ApplicationTests.java
README.md
run.ps1
```

## Appointment conflict detection

`AppointmentService` reads the persisted appointment list before booking or rescheduling. It rejects a request if an appointment for the same doctor has the same `LocalDate` and `LocalTime` and is still `BOOKED`. Cancelled records remain in history but are excluded from the conflict predicate, so their slots can be booked again. Rescheduling ignores the appointment being moved but checks every other active booking. Since the repositories load CSV rows each time, the rule applies equally after restarting the application.

The selected time must also fall within the doctor's configured available hours, shown as `HH:mm-HH:mm`. Appointments before the current `LocalDateTime` are rejected.

## Data files

The application stores CSV data under `%USERPROFILE%\.codenova-hospital\data` by default:

- `patients.csv`
- `doctors.csv`
- `appointments.csv`

Each file has a header row. Fields are quoted and escaped according to CSV quoting rules. Writes are made through a temporary file followed by an atomic replacement where supported. Missing files are initialized on first save; malformed individual rows are reported to standard error and skipped rather than preventing valid records from loading.

To select another data directory:

```powershell
.\run.ps1 -DataDirectory "C:\path\to\hospital-data"
```

## Installation and execution in VS Code

Install a JDK 17 or newer and open this project folder in VS Code. For an actual Java 17 runtime, install/select JDK 17; the current development machine used to prepare this project has JDK 25, so it can compile against the Java 17 API but does not provide a Java 17 runtime check.

Open the integrated PowerShell terminal in the project folder:

```powershell
.\run.ps1
```

The script compiles all main Java sources using `javac --release 17` into `out\`, then starts the desktop application. Alternatively, compile and run manually:

```powershell
$sources = Get-ChildItem .\src\main\java -Recurse -Filter *.java | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force .\out | Out-Null
javac --release 17 -encoding UTF-8 -d .\out $sources
java -cp .\out com.codenova.hospital.Main
```

## Tests

The test harness uses only the JDK and temporary CSV data. Run it from PowerShell:

```powershell
$main = Get-ChildItem .\src\main\java -Recurse -Filter *.java | ForEach-Object { $_.FullName }
$tests = Get-ChildItem .\src\test\java -Recurse -Filter *.java | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force .\out | Out-Null
javac --release 17 -encoding UTF-8 -d .\out $main $tests
java -cp .\out com.codenova.hospital.ApplicationTests
```

The checks cover patient and doctor registration, duplicate patient IDs, successful booking, double booking, past dates, rescheduling, cancellation, reuse of a cancelled slot, CSV round-trips, restart persistence, and conflict detection after restart.

## Sample application workflow

1. Launch the app; the dashboard shows the sample doctor directory and current record totals.
2. Open **Patients** and register a patient with a unique ID and valid contact number.
3. Open **Appointments**, select a patient and doctor, enter a future date and a time within the doctor's listed availability, and book.
4. Try booking the same doctor's slot again to see the unavailable-slot message.
5. Select an active booking to reschedule or cancel it. A cancelled slot can then be booked again.
6. Open **Appointment History** to search cancelled or completed appointment records.

## Sample screenshots

## Screenshots

### 1. Application Overview
Displays the main dashboard of the Hospital Patient & Appointment Scheduler.

![Overview](screenshots/overview.png)

### 2. Patient Management
Displays registered patient information.

![Patients](screenshots/patients.png)

### 3. Doctor Management
Displays doctor details and specializations.

![Doctors](screenshots/doctors.png)

### 4. Appointment Booking
Displays the appointment booking interface.

![Appointment](screenshots/appointment.png)

### 5. Appointment History
Displays previously booked appointments.

![Appointment History](screenshots/appointment%20history.png)