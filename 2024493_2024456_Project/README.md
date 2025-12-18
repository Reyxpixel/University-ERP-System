IIITD ERP System

A desktop application written in Java using Swing that helps us manage courses, class sections, enrollments, and grades. The system supports three types of users which are Students, Instructors, and Administrators.

Common Features
- Login System: Secure authentication with password hashing
- Role-based Dashboards: Each user type has a customized dashboard
- Change Password: Users can change their passwords from the login screen or their dashboard
- Modern UI: Clean, modern interface with rounded buttons and consistent styling

Student Features
- Course Catalog: Browse available courses with details (code, title, credits, capacity, instructor)
- Registration: Register for course sections (with availability checks)
- Drop Sections: Drop registered sections before deadline
- Timetable: View registered sections organized by day/time
- Grades: View assessment components and final grades
- Transcript: Download transcript (CSV format)

Instructor Features
- My Sections: View assigned sections for the current term
- Grade Entry: Enter scores for assessments and compute final grades
- Class Statistics: View simple statistics (averages, etc.)
- Grading Management: Expand student rows to enter detailed grades

Admin Features
- User Management: Add users (students/instructors/admins)
- Course Management: Create/edit courses and sections
- Section Assignment: Assign instructors to sections
- Maintenance Mode: Toggle maintenance mode (view-only for students/instructors)
- Statistics Dashboard: View system-wide statistics

Requirements

- Java: JDK 11 or higher
- SQLite JDBC Driver: Included in "lib/sqlite-jdbc-3.50.3.0.jar"

Database Structure

The application uses two separate databases:

Auth DB ("data/auth.db")
- users: Stores username, password_hash, and role
- Passwords are stored as secure hashes (never plaintext)

ERP DB ("data/erp.db")
- students: Student profiles (user_id, roll_no, program, year)
- instructors: Instructor profiles (user_id, department)
- courses: Course information (code, title, credits)
- sections: Section details (course_id, instructor_id, day_time, room, capacity, semester, year)
- enrollments: Student enrollments (student_id, section_id, status)
- grades: Grade records (enrollment_id, component, score, final_grade)
- settings: System settings (key, value) including maintenance_mode

COMPILING:

Windows (PowerShell):
if (!(Test-Path out)) { New-Item -ItemType Directory -Path out | Out-Null }
$sources = Get-ChildItem -Recurse -File -Path src -Filter *.java | ForEach-Object { $_.FullName }
javac -cp "lib\sqlite-jdbc-3.50.3.0.jar" -d out $sources

Linux/Mac:
mkdir -p out
find src -name "*.java" > sources.txt
javac -cp "lib/sqlite-jdbc-3.50.3.0.jar" -d out @sources.txt
rm sources.txt

RUNNING:

Windows (PowerShell):
java --enable-native-access=ALL-UNNAMED -cp "out;lib\sqlite-jdbc-3.50.3.0.jar" Main

Linux/Mac:

java --enable-native-access=ALL-UNNAMED -cp "out:lib/sqlite-jdbc-3.50.3.0.jar" Main

Default Accounts
| Username | Password | Role |
|----------|----------|------|
| admin1 | adminpass | Admin |
| inst1 | instpass | Instructor |
| stu1 | stupass | Student |
| stu2 | stupass | Student |

These accounts and some additional database testing accounts are automatically created on first run. You can change passwords after logging in.

Project Structure

Project/
├── data/              # Database files
│   ├── auth.db
│   └── erp.db
├── lib/               # External libraries
│   └── sqlite-jdbc-3.50.3.0.jar
├── src/               # Source code
│   ├── db/
│   ├── model/
│   ├── service/
│   ├── ui/
│   └── util/
├── README.md          # Documentation
└── Main.java          # Entry point


Security Features

- Password Hashing: All passwords are hashed using a secure algorithm (stored in "util/PasswordUtils.java")
- Separate Auth DB: Authentication data is stored separately from ERP data
- Role-based Access: Each user can only access features appropriate to their role
- Maintenance Mode: Admins can enable maintenance mode to prevent changes while allowing viewing

Access Rules

 Admin
- Full control over all system features
- Can manage users, courses, sections, and assignments
- Can toggle maintenance mode

 Instructor
- Can only manage their own assigned sections
- Can enter grades for students in their sections
- Cannot modify other instructors' data

 Student
- Can only view and manage their own registrations
- Can register/drop sections (when maintenance mode is off)
- Cannot view or modify other students' data

Maintenance Mode

When maintenance mode is enabled:
- Students and instructors can still log in and view data
- All write operations (register, drop, grade entry) are blocked
- A visible banner is displayed in the UI
- Only admins can toggle maintenance mode

