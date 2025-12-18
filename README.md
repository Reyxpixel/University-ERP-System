University ERP System
================

Java Swing desktop ERP portal (IIIT-Delhi themed) for managing:

- Courses and sections
- Enrollment / registration workflows
- Grading and transcript export
- Admin operations (users, course offerings, maintenance mode, backup/restore)

The application supports three roles:

- **Student**
- **Instructor**
- **Admin**

## Table of contents

- [Features](#features)
- [Tech stack](#tech-stack)
- [Diagrams and deliverables](#diagrams-and-deliverables)
- [Getting started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Compile](#compile)
  - [Run](#run)
- [Default accounts (seed data)](#default-accounts-seed-data)
- [Databases](#databases)
- [Backup and restore (CSV)](#backup-and-restore-csv)
- [Transcript export](#transcript-export)
- [Project structure](#project-structure)
- [Security notes](#security-notes)
- [Troubleshooting](#troubleshooting)
- [Maintenance mode](#maintenance-mode)
- [License](#license)

## Features

### Common

- **Authentication**: Login with hashed passwords
- **Role-based dashboards**: Different UI per role
- **Change password**: From login screen and/or inside dashboard
- **UI**: Modern Swing UI components with consistent styling

### Student

- **Browse catalog**: View available courses/sections with capacity and instructor details
- **Register / drop**: Enroll in sections with capacity checks
- **Timetable**: View registered sections by day/time
- **Grades view**: View grades for enrolled courses
- **Transcript**: Export transcript as **CSV** (PDF export is currently a placeholder)

### Instructor

- **My sections**: View assigned sections
- **Grade entry**: Enter/update grades for students in instructor's sections
- **Class overview**: View basic statistics/summary

### Admin

- **User management**: Create/delete users and update credentials
- **Course/section management**: Maintain courses and section offerings
- **Instructor assignment**: Assign instructors to sections
- **Maintenance mode**: Toggle read-only mode for Students/Instructors
- **Backup/restore**: Export/import both databases as CSV files

## Tech stack

- **Language**: Java (JDK 11+)
- **UI**: Java Swing
- **Database**: SQLite
- **DB driver**: `sqlite-jdbc-3.50.3.0.jar` (included under `lib/`)

## Diagrams and deliverables

The repository includes documentation assets you can view directly on GitHub:

- **Use case / feature list**
  - `2024493_2024456_useCaseFeatureListDiagram.jpg`
  - ![Use case / feature list](2024493_2024456_useCaseFeatureListDiagram.jpg)
- **Student enrollment flow**
  - `2024493_2024456_studentEnrollDiagram.jpg`
  - ![Student enrollment flow](2024493_2024456_studentEnrollDiagram.jpg)
- **Instructor grading flow**
  - `2024493_2024456_instrGradingDiagram.jpg`
  - ![Instructor grading flow](2024493_2024456_instrGradingDiagram.jpg)
- **Admin maintenance flow**
  - `2024493_2024456_adminMaintenanceDiagram.jpg`
  - ![Admin maintenance flow](2024493_2024456_adminMaintenanceDiagram.jpg)

Other deliverables:

- `2024493_2024456_Report.pdf`
- `2024493_2024456_Testing.pdf`
- `2024493_2024456_demo.mkv`

## Getting started

### Prerequisites

- **Java**: JDK 11 or newer
- **OS**: Windows / Linux / macOS

### Compile

From the repository root (where `src/`, `lib/`, and `data/` live):

#### Windows (PowerShell)

```powershell
if (!(Test-Path out)) { New-Item -ItemType Directory -Path out | Out-Null }
$sources = Get-ChildItem -Recurse -File -Path src -Filter *.java | ForEach-Object { $_.FullName }
javac -cp "lib\sqlite-jdbc-3.50.3.0.jar" -d out $sources
```

#### Linux / macOS

```bash
mkdir -p out
find src -name "*.java" > sources.txt
javac -cp "lib/sqlite-jdbc-3.50.3.0.jar" -d out @sources.txt
rm sources.txt
```

### Run

Note: the `--enable-native-access=ALL-UNNAMED` flag is used to ensure compatibility with the bundled SQLite JDBC driver on newer Java versions.

#### Windows (PowerShell)

```powershell
java --enable-native-access=ALL-UNNAMED -cp "out;lib\sqlite-jdbc-3.50.3.0.jar" Main
```

#### Linux / macOS

```bash
java --enable-native-access=ALL-UNNAMED -cp "out:lib/sqlite-jdbc-3.50.3.0.jar" Main
```

## Default accounts (seed data)

On startup, the entry point (`Main.java`) initializes the databases and creates demo users.

Important behavior to be aware of:

- The current `Main.java` **clears existing data** (`clearAllData()` and `clearAllUsers()`) and then re-seeds demo data.
- This is useful for testing/demos, but means data will not persist across runs unless you adjust that logic.

Common demo accounts:

| Username | Password | Role |
|----------|----------|------|
| `admin1` | `adminpass` | `admin` |
| `inst1` | `instpass` | `instructor` |
| `stu1` | `stupass` | `student` |
| `stu2` | `stupass` | `student` |

## Databases

The application uses two SQLite databases under `data/`:

### Auth DB (`data/auth.db`)

- `users`
  - `username` (PK)
  - `password_hash`
  - `role`

### ERP DB (`data/erp.db`)

Tables (created in `src/db/erpDB.java`):

- `students`
- `instructors`
- `courses`
- `sections`
- `enrollments`
- `grades`
- `grading_criteria`
- `grade_breakdown`
- `settings` (includes `maintenance_mode`)

## Backup and restore (CSV)

The admin dashboard supports CSV backup/restore via `src/util/BackupManager.java`:

- Export creates **one CSV per table**.
- Filenames are prefixed as:
  - `erp_<table>.csv` for ERP DB tables
  - `auth_users.csv` for the Auth DB

## Transcript export

From the **Student Dashboard**:

- Click **Download CSV** to export transcript.
- Default suggested filename:
  - `<Student_Name>_transcript.csv` (spaces converted to underscores)
- **Download PDF** currently shows an info message (PDF export is not implemented yet).

## Project structure

```
.
├── data/
│   ├── auth.db
│   └── erp.db
├── lib/
│   └── sqlite-jdbc-3.50.3.0.jar
├── src/
│   ├── db/
│   ├── model/
│   ├── service/
│   ├── ui/
│   └── util/
├── README.md
└── src/Main.java
```

## Security notes

- Passwords are not stored in plaintext.
- Password hashing is implemented in `src/util/PasswordUtils.java` using **SHA-256**.
- Authentication is isolated in a separate database (`data/auth.db`).

## Troubleshooting

- **Wrong classpath separator**:
  - Windows uses `;` in `-cp`
  - Linux/macOS uses `:` in `-cp`
- **Images not loading**:
  - Run the app from the project root so relative paths like `src/ui/Universitybackground.png` resolve.
- **SQLite JDBC errors on newer Java**:
  - Ensure you run with `--enable-native-access=ALL-UNNAMED` as shown above.
- **"Database got cleared" surprise**:
  - This is expected with the current `Main.java` seed logic (clears + re-seeds at startup).

## Maintenance mode

When maintenance mode is enabled:
- Students and instructors can still log in and view data
- All write operations (register, drop, grade entry) are blocked
- A visible banner is displayed in the UI
- Only admins can toggle maintenance mode

## License

No license file is included in this repository. This project appears to be for academic/educational use.

