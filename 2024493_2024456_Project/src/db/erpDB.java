package db;

import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class erpDB {

    private static final String DB_URL = "jdbc:sqlite:data/erp.db";

    public erpDB() {
        String students = """
                CREATE TABLE IF NOT EXISTS students (
                    student_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    email TEXT UNIQUE NOT NULL,
                    program TEXT
                );
                """;
        String instructors = """
                CREATE TABLE IF NOT EXISTS instructors (
                    instructor_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    email TEXT UNIQUE NOT NULL,
                    department TEXT
                );
                """;
        String courses = """
                CREATE TABLE IF NOT EXISTS courses (
                    course_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    code TEXT UNIQUE NOT NULL,
                    title TEXT NOT NULL,
                    credits INTEGER
                );
                """;
        String sections = """
                CREATE TABLE IF NOT EXISTS sections (
                    section_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    course_id INTEGER NOT NULL,
                    instructor_id INTEGER,
                    name TEXT NOT NULL DEFAULT 'Section A',
                    capacity INTEGER NOT NULL DEFAULT 60,
                    room TEXT,
                    timetable TEXT,
                    FOREIGN KEY(course_id) REFERENCES courses(course_id),
                    FOREIGN KEY(instructor_id) REFERENCES instructors(instructor_id)
                );
                """;
        String enrollments = """
                CREATE TABLE IF NOT EXISTS enrollments (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_id INTEGER NOT NULL,
                    section_id INTEGER NOT NULL,
                    grade_id INTEGER,
                    FOREIGN KEY(student_id) REFERENCES students(student_id),
                    FOREIGN KEY(section_id) REFERENCES sections(section_id)
                );
                """;
        String grades = """
                CREATE TABLE IF NOT EXISTS grades (
                    grade_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    enroll_id INTEGER NOT NULL,
                    grade TEXT,
                    FOREIGN KEY(enroll_id) REFERENCES enrollments(id)
                );
                """;
        String settings = """
                CREATE TABLE IF NOT EXISTS settings (
                    key TEXT PRIMARY KEY,
                    value TEXT
                );
                """;
        String gradingCriteria = """
                CREATE TABLE IF NOT EXISTS grading_criteria (
                    criteria_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    section_id INTEGER NOT NULL,
                    type TEXT NOT NULL,
                    name TEXT NOT NULL,
                    weightage REAL NOT NULL,
                    FOREIGN KEY(section_id) REFERENCES sections(section_id)
                );
                """;
        String gradeBreakdown = """
                CREATE TABLE IF NOT EXISTS grade_breakdown (
                    breakdown_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    enrollment_id INTEGER NOT NULL,
                    criteria_id INTEGER NOT NULL,
                    score REAL NOT NULL,
                    FOREIGN KEY(enrollment_id) REFERENCES enrollments(id),
                    FOREIGN KEY(criteria_id) REFERENCES grading_criteria(criteria_id)
                );
                """;

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            migrateSectionsTable();

            stmt.execute(students);
            stmt.execute(instructors);
            stmt.execute(courses);
            stmt.execute(sections);
            stmt.execute(enrollments);
            stmt.execute(grades);
            stmt.execute(settings);
            stmt.execute(gradingCriteria);
            stmt.execute(gradeBreakdown);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    private static Connection connect() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        conn.setAutoCommit(true);
        try (Statement stmt = conn.createStatement()) {
            try {
                stmt.execute("PRAGMA journal_mode=WAL");
            } catch (SQLException e){}
            stmt.execute("PRAGMA busy_timeout=3000");
        }
        return conn;
    }
    public boolean addStudent(String name, String email, String program) {
        String sql = "INSERT INTO students (name, email, program) VALUES (?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)){

            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, program);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public Student getStudentById(int id) {
        String sql = "SELECT * FROM students WHERE student_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Student(
                            rs.getInt("student_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("program")
                    );
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY name";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("program")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    public boolean updateStudent(int id, String name, String email, String program) {
        String sql = "UPDATE students SET name=?, email=?, program=? WHERE student_id=?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, program);
            stmt.setInt(4, id);
            stmt.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE student_id=?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean addInstructor(String name, String email, String department) {
        String sql = "INSERT INTO instructors (name, email, department) VALUES (?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, department);
            stmt.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public Instructor getInstructorById(int id) {
        String sql = "SELECT * FROM instructors WHERE instructor_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Instructor(
                            rs.getInt("instructor_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("department")
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public List<Instructor> getAllInstructors() {
        List<Instructor> list = new ArrayList<>();

        String sql = "SELECT * FROM instructors ORDER BY name";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(new Instructor(
                        rs.getInt("instructor_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("department")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    public boolean updateInstructor(int id, String name, String email, String department) {
        String sql = "UPDATE instructors SET name=?, email=?, department=? WHERE instructor_id=?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);
            stmt.setString(2, email);
            stmt.setString(3, department);
            stmt.setInt(4, id);
            stmt.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean deleteInstructor(int id) {
        String sql = "DELETE FROM instructors WHERE instructor_id=?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean addCourse(String code, String title, int credits) {
        String sql = "INSERT INTO courses (code, title, credits) VALUES (?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, code);
            stmt.setString(2, title);
            stmt.setInt(3, credits);
            stmt.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public Course getCourseById(int id) {
        String sql = "SELECT * FROM courses WHERE course_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Course(
                            rs.getInt("course_id"),
                            rs.getString("code"),
                            rs.getString("title"),
                            rs.getInt("credits")
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    public List<Course> getAllCourses() {
        List<Course> list = new ArrayList<>();

        String sql = "SELECT * FROM courses ORDER BY code";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(new Course(
                        rs.getInt("course_id"),
                        rs.getString("code"),
                        rs.getString("title"),
                        rs.getInt("credits")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    public boolean updateCourse(int id, String code, String title, int credits) {
        String sql = "UPDATE courses SET code=?, title=?, credits=? WHERE course_id=?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, code);
            stmt.setString(2, title);
            stmt.setInt(3, credits);
            stmt.setInt(4, id);
            stmt.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean deleteCourse(int id) {
        String sql = "DELETE FROM courses WHERE course_id=?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean addSection(int courseId, Integer instructorId, String name, int capacity, String room, String timetable) {
        String sql = "INSERT INTO sections (course_id, instructor_id, name, capacity, room, timetable) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, courseId);
            if (instructorId == null) {
                stmt.setNull(2, Types.INTEGER);
            } else {
                stmt.setInt(2, instructorId);
            }
            stmt.setString(3, name);
            stmt.setInt(4, capacity);
            stmt.setString(5, room);
            stmt.setString(6, timetable);
            stmt.executeUpdate();
            
            // okay
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    int sectionId = rs.getInt(1);
                    initializeDefaultGradingCriteria(sectionId);
                }
            }
            
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private void initializeDefaultGradingCriteria(int sectionId) {
        try (Connection conn = connect()) {
            // why we checking here big man?
            String checkSql = "SELECT COUNT(*) FROM grading_criteria WHERE section_id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, sectionId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return; // Criteria already exist
                    }
                }
            }
            String sql = "INSERT INTO grading_criteria (section_id, type, name, weightage) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, sectionId);
                stmt.setString(2, "midsem");
                stmt.setString(3, "Midsem Examination");
                stmt.setFloat(4, 50.0f);
                stmt.executeUpdate();
                
                stmt.setInt(1, sectionId);
                stmt.setString(2, "endsem");
                stmt.setString(3, "Endsem Examination");
                stmt.setFloat(4, 50.0f);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Section getSectionById(int id) {
        String sql = "SELECT * FROM sections WHERE section_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapSection(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Section> getSectionsByCourse(int courseId) {
        List<Section> list = new ArrayList<>();
        String sql = "SELECT * FROM sections WHERE course_id = ? ORDER BY name";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, courseId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSection(rs));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Section> getAllSections() {
        List<Section> list = new ArrayList<>();
        String sql = "SELECT * FROM sections ORDER BY course_id, section_id";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapSection(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateSection(int id, int courseId, Integer instructorId, String name, int capacity, String room, String timetable) {
        String sql = "UPDATE sections SET course_id=?, instructor_id=?, name=?, capacity=?, room=?, timetable=? WHERE section_id=?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, courseId);
            if (instructorId == null) {
                stmt.setNull(2, Types.INTEGER);
            } else {
                stmt.setInt(2, instructorId);
            }
            stmt.setString(3, name);
            stmt.setInt(4, capacity);
            stmt.setString(5, room);
            stmt.setString(6, timetable);
            stmt.setInt(7, id);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean assignInstructorToSection(int sectionId, Integer instructorId) {
        String sql = "UPDATE sections SET instructor_id=? WHERE section_id=?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (instructorId == null) {
                stmt.setNull(1, Types.INTEGER);
            } else {
                stmt.setInt(1, instructorId);
            }
            stmt.setInt(2, sectionId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteSection(int id) {
        String sql = "DELETE FROM sections WHERE section_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public int getSectionCountForCourse(int courseId) {
        String sql = "SELECT COUNT(*) AS total FROM sections WHERE course_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, courseId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public String getInstructorNameForCourse(int courseId) {
        String sql = """
            SELECT i.name 
            FROM instructors i
            JOIN sections s ON i.instructor_id = s.instructor_id
            WHERE s.course_id = ?
            """;

        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, courseId);
            try (ResultSet rs = stmt.executeQuery()) {
                String first = null;
                boolean multiple = false;

                while (rs.next()) {
                    if (first == null) {
                        first = rs.getString("name");
                    } else {
                        multiple = true;
                        break;
                    }
                }

                if (first == null) return "";
                if (multiple) return "Multiple";
                return first;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }


    public int getEnrollmentCountForSection(int sectionId) {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE section_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sectionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public List<Student> getStudentsForSection(int sectionId) {
        List<Student> list = new ArrayList<>();
        String sql = """
                SELECT s.student_id, s.name, s.email, s.program
                FROM students s
                INNER JOIN enrollments e ON e.student_id = s.student_id
                WHERE e.section_id = ?
                ORDER BY s.name
                """;
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, sectionId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Student(
                            rs.getInt("student_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("program")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean createEnrollment(int studentId, int sectionId) {
        String sql = "INSERT INTO enrollments (student_id, section_id, grade_id) VALUES (?, ?, NULL)";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            pstmt.setInt(2, sectionId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Enrollment getEnrollmentById(int id) {
        String sql = "SELECT id, student_id, section_id, grade_id FROM enrollments WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) return null;

                return new Enrollment(
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getInt("section_id"),
                        (Integer) rs.getObject("grade_id")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Enrollment> getEnrollmentsByStudent(int studentId) {
        List<Enrollment> list = new ArrayList<>();
        String sql = "SELECT id, student_id, section_id, grade_id FROM enrollments WHERE student_id = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Enrollment(
                            rs.getInt("id"),
                            rs.getInt("student_id"),
                            rs.getInt("section_id"),
                            (Integer) rs.getObject("grade_id")
                    ));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Enrollment> getAllEnrollments() {
        List<Enrollment> list = new ArrayList<>();
        String sql = "SELECT id, student_id, section_id, grade_id FROM enrollments";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                list.add(new Enrollment(
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getInt("section_id"),
                        (Integer) rs.getObject("grade_id")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateEnrollmentGrade(int enrollmentId, int gradeId) {
        String sql = "UPDATE enrollments SET grade_id = ? WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, gradeId);
            pstmt.setInt(2, enrollmentId);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteEnrollment(int id) {
        String sql = "DELETE FROM enrollments WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean setSetting(String key, String value) {
        String sql = "INSERT INTO Settings (key, value) VALUES (?, ?) " +
                "ON CONFLICT(key) DO UPDATE SET value = excluded.value";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, key);
            pstmt.setString(2, value);
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Settings getSetting(String key) {
        String sql = "SELECT key, value FROM Settings WHERE key = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, key);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) return null;

                return new Settings(
                        rs.getString("key"),
                        rs.getString("value")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Settings> getAllSettings() {
        List<Settings> list = new ArrayList<>();
        String sql = "SELECT key, value FROM Settings";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Settings(
                        rs.getString("key"),
                        rs.getString("value")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }


    public List<String> getCourseCodesForStudent(int studentId) {
        List<String> courses = new ArrayList<>();
        String sql = """
                SELECT DISTINCT c.code || ' • ' || IFNULL(sec.name, 'Section') AS label
                FROM enrollments e
                INNER JOIN sections sec ON sec.section_id = e.section_id
                INNER JOIN courses c ON c.course_id = sec.course_id
                WHERE e.student_id = ?
                ORDER BY c.code
                """;
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    courses.add(rs.getString("label"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courses;
    }

    public List<String> getCourseCodesForInstructor(int instructorId) {
        List<String> courses = new ArrayList<>();
        String sql = """
                SELECT DISTINCT c.code || ' • ' || IFNULL(sec.name, 'Section') AS label
                FROM sections sec
                INNER JOIN courses c ON c.course_id = sec.course_id
                WHERE sec.instructor_id = ?
                ORDER BY c.code
                """;
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, instructorId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    courses.add(rs.getString("label"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courses;
    }

    private Section mapSection(ResultSet rs) throws SQLException {
        return new Section(
                rs.getInt("section_id"),
                rs.getInt("course_id"),
                (Integer) rs.getObject("instructor_id"),
                rs.getString("name") != null ? rs.getString("name") : "Section A",
                rs.getInt("capacity"),
                rs.getString("room"),
                rs.getString("timetable")
        );
    }

    public static Student getStudentByEmailStatic(String email) {
        String sql = "SELECT * FROM students WHERE email=?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Student(
                            rs.getInt("student_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("program")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Instructor getInstructorByEmailStatic(String email) {
        String sql = "SELECT * FROM instructors WHERE email=?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Instructor(
                            rs.getInt("instructor_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("department")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }


    @Deprecated
    public static ResultSet getStudentByEmail(String email) throws Exception {
        String sql = "SELECT * FROM students WHERE email=?";
        Connection conn = connect();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, email);
        return stmt.executeQuery();
    }


    @Deprecated
    public static ResultSet getInstructorByEmail(String email) throws Exception {
        String sql = "SELECT * FROM instructors WHERE email=?";
        Connection conn = connect();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, email);
        return stmt.executeQuery();
    }

    public int getStudentCount() {
        return getCount("students");
    }

    public int getInstructorCount() {
        return getCount("instructors");
    }

    public int getCourseCount() {
        return getCount("courses");
    }

    private int getCount(String table) {
        String sql = "SELECT COUNT(*) FROM " + table;
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
    private void ensureColumn(String table, String column, String definition) {
        String sql = "ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition;
        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException ignored) {}
    }

    private void migrateSectionsTable() {
        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            boolean hasSemester = false;
            boolean hasRoom = false;
            try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(sections)")) {
                while (rs.next()) {
                    String colName = rs.getString("name");
                    if ("semester".equalsIgnoreCase(colName)) {
                        hasSemester = true;
                    }
                    if ("room".equalsIgnoreCase(colName)) {
                        hasRoom = true;
                    }
                }
            } catch (SQLException e) {

                return;
            }

            if (hasSemester) {

                System.out.println("Migrating sections table from old schema...");


                stmt.execute("""
                    CREATE TABLE IF NOT EXISTS sections_new (
                        section_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        course_id INTEGER NOT NULL,
                        instructor_id INTEGER,
                        name TEXT NOT NULL DEFAULT 'Section A',
                        capacity INTEGER NOT NULL DEFAULT 60,
                        room TEXT,
                        timetable TEXT,
                        FOREIGN KEY(course_id) REFERENCES courses(course_id),
                        FOREIGN KEY(instructor_id) REFERENCES instructors(instructor_id)
                    )
                    """);


                try {

                    String copySql;
                    if (hasRoom) {
                        copySql = """
                            INSERT INTO sections_new (section_id, course_id, instructor_id, name, capacity, room, timetable)
                            SELECT section_id, course_id, instructor_id, 
                                   COALESCE(name, 'Section A') as name,
                                   COALESCE(capacity, 60) as capacity,
                                   room,
                                   COALESCE(timetable, '') as timetable
                            FROM sections
                            """;
                    } else {
                        copySql = """
                            INSERT INTO sections_new (section_id, course_id, instructor_id, name, capacity, room, timetable)
                            SELECT section_id, course_id, instructor_id, 
                                   COALESCE(name, 'Section A') as name,
                                   COALESCE(capacity, 60) as capacity,
                                   NULL as room,
                                   COALESCE(timetable, '') as timetable
                            FROM sections
                            """;
                    }

                    stmt.execute(copySql);


                    stmt.execute("DROP TABLE sections");
                    stmt.execute("ALTER TABLE sections_new RENAME TO sections");
                    System.out.println("Sections table migration completed successfully.");
                } catch (SQLException e) {

                    try {
                        stmt.execute("DROP TABLE sections_new");
                    } catch (SQLException ignored) {}
                    System.err.println("Migration failed, keeping old schema: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {

                if (!hasRoom) {
                    ensureColumn("sections", "room", "TEXT");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public Grade getGradeById(int gradeId) {
        String sql = "SELECT * FROM grades WHERE grade_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, gradeId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Grade(
                            rs.getInt("grade_id"),
                            rs.getInt("enroll_id"),
                            rs.getString("grade")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Grade> getGradesByEnrollment(int enrollmentId) {
        List<Grade> list = new ArrayList<>();
        String sql = "SELECT * FROM grades WHERE enroll_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Grade(
                            rs.getInt("grade_id"),
                            rs.getInt("enroll_id"),
                            rs.getString("grade")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Enrollment> getEnrollmentsWithGradesByStudent(int studentId) {
        List<Enrollment> list = new ArrayList<>();
        String sql = "SELECT id, student_id, section_id, grade_id FROM enrollments WHERE student_id = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Enrollment(
                            rs.getInt("id"),
                            rs.getInt("student_id"),
                            rs.getInt("section_id"),
                            (Integer) rs.getObject("grade_id")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public int getTotalCreditsForStudent(int studentId) {
        String sql = """
                SELECT SUM(c.credits) as total
                FROM enrollments e
                INNER JOIN sections s ON e.section_id = s.section_id
                INNER JOIN courses c ON s.course_id = c.course_id
                WHERE e.student_id = ?
                """;
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getRegisteredCourseCount(int studentId) {
        String sql = "SELECT COUNT(DISTINCT s.course_id) as count FROM enrollments e INNER JOIN sections s ON e.section_id = s.section_id WHERE e.student_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("count");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }


    public List<Section> getSectionsByInstructor(int instructorId) {
        List<Section> list = new ArrayList<>();
        String sql = "SELECT * FROM sections WHERE instructor_id = ? ORDER BY course_id, name";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, instructorId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSection(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }


    public List<Enrollment> getEnrollmentsBySection(int sectionId) {
        List<Enrollment> list = new ArrayList<>();
        String sql = "SELECT id, student_id, section_id, grade_id FROM enrollments WHERE section_id = ?";
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, sectionId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Enrollment(
                            rs.getInt("id"),
                            rs.getInt("student_id"),
                            rs.getInt("section_id"),
                            (Integer) rs.getObject("grade_id")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }


    public int createOrUpdateGrade(int enrollmentId, float sgpa) {

        String checkSql = "SELECT grade_id FROM grades WHERE enroll_id = ?";
        try (Connection conn = connect();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, enrollmentId);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {

                    int gradeId = rs.getInt("grade_id");
                    String updateSql = "UPDATE grades SET grade = ? WHERE grade_id = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setString(1, String.valueOf(sgpa));
                        updateStmt.setInt(2, gradeId);
                        updateStmt.executeUpdate();
                    }

                    updateEnrollmentGrade(enrollmentId, gradeId);
                    return gradeId;
                } else {

                    String insertSql = "INSERT INTO grades (enroll_id, grade) VALUES (?, ?)";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                        insertStmt.setInt(1, enrollmentId);
                        insertStmt.setString(2, String.valueOf(sgpa));
                        insertStmt.executeUpdate();
                        try (ResultSet generatedKeys = insertStmt.getGeneratedKeys()) {
                            if (generatedKeys.next()) {
                                int gradeId = generatedKeys.getInt(1);

                                updateEnrollmentGrade(enrollmentId, gradeId);
                                return gradeId;
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }


    public Float getAverageSGPAForStudent(int studentId) {
        String sql = """
                SELECT AVG(CAST(g.grade AS REAL)) as avg_sgpa
                FROM enrollments e
                INNER JOIN grades g ON e.grade_id = g.grade_id
                WHERE e.student_id = ? AND g.grade IS NOT NULL AND g.grade != ''
                """;
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    double avg = rs.getDouble("avg_sgpa");
                    if (!rs.wasNull()) {
                        return (float) avg;
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void clearAllData() {
        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DELETE FROM grade_breakdown");
            stmt.execute("DELETE FROM grading_criteria");
            stmt.execute("DELETE FROM grades");
            stmt.execute("DELETE FROM enrollments");
            stmt.execute("DELETE FROM sections");
            stmt.execute("DELETE FROM courses");
            stmt.execute("DELETE FROM students");
            stmt.execute("DELETE FROM instructors");
            stmt.execute("DELETE FROM settings");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public List<GradingCriteria> getGradingCriteriaBySection(int sectionId) {
        List<GradingCriteria> list = new ArrayList<>();
        String sql = "SELECT criteria_id, section_id, type, name, weightage FROM grading_criteria WHERE section_id = ? ORDER BY criteria_id";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new GradingCriteria(
                        rs.getInt("criteria_id"),
                        rs.getInt("section_id"),
                        rs.getString("type"),
                        rs.getString("name"),
                        rs.getFloat("weightage")
                    ));
                }
            }
            // If no criterions exist, init default criteria for already existing sections
            if (list.isEmpty()) {
                initializeDefaultGradingCriteria(sectionId);
                // Retry thing
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        list.add(new GradingCriteria(
                            rs.getInt("criteria_id"),
                            rs.getInt("section_id"),
                            rs.getString("type"),
                            rs.getString("name"),
                            rs.getFloat("weightage")
                        ));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public int addGradingCriteria(int sectionId, String type, String name, float weightage) {
        String sql = "INSERT INTO grading_criteria (section_id, type, name, weightage) VALUES (?, ?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, sectionId);
            stmt.setString(2, type);
            stmt.setString(3, name);
            stmt.setFloat(4, weightage);
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
    
    public boolean updateGradingCriteriaWeightage(int criteriaId, float weightage) {
        String sql = "UPDATE grading_criteria SET weightage = ? WHERE criteria_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setFloat(1, weightage);
            stmt.setInt(2, criteriaId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateGradingCriteriaName(int criteriaId, String name) {
        String sql = "UPDATE grading_criteria SET name = ? WHERE criteria_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setInt(2, criteriaId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteGradingCriteria(int criteriaId) {
        String deleteBreakdownSql = "DELETE FROM grade_breakdown WHERE criteria_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(deleteBreakdownSql)) {
            stmt.setInt(1, criteriaId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String sql = "DELETE FROM grading_criteria WHERE criteria_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, criteriaId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public int getQuizCountForSection(int sectionId) {
        String sql = "SELECT COUNT(*) FROM grading_criteria WHERE section_id = ? AND type = 'quiz'";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, sectionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    public List<GradeBreakdown> getGradeBreakdownByEnrollment(int enrollmentId) {
        List<GradeBreakdown> list = new ArrayList<>();
        String sql = "SELECT breakdown_id, enrollment_id, criteria_id, score FROM grade_breakdown WHERE enrollment_id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, enrollmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new GradeBreakdown(
                        rs.getInt("breakdown_id"),
                        rs.getInt("enrollment_id"),
                        rs.getInt("criteria_id"),
                        rs.getFloat("score")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    public boolean saveOrUpdateGradeBreakdown(int enrollmentId, int criteriaId, float score) {
        String checkSql = "SELECT breakdown_id FROM grade_breakdown WHERE enrollment_id = ? AND criteria_id = ?";
        try (Connection conn = connect();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setInt(1, enrollmentId);
            checkStmt.setInt(2, criteriaId);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    int breakdownId = rs.getInt("breakdown_id");
                    String updateSql = "UPDATE grade_breakdown SET score = ? WHERE breakdown_id = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setFloat(1, score);
                        updateStmt.setInt(2, breakdownId);
                        updateStmt.executeUpdate();
                    }
                    return true;
                } else {
                    String insertSql = "INSERT INTO grade_breakdown (enrollment_id, criteria_id, score) VALUES (?, ?, ?)";
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                        insertStmt.setInt(1, enrollmentId);
                        insertStmt.setInt(2, criteriaId);
                        insertStmt.setFloat(3, score);
                        insertStmt.executeUpdate();
                    }
                    return true;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public float calculateFinalScore(int enrollmentId) {
        // Get criteria and stuff for the section
        Enrollment enrollment = getEnrollmentById(enrollmentId);
        if (enrollment == null) return 0;
        Section section = getSectionById(enrollment.getSectionId());
        if (section == null) return 0;
        List<GradingCriteria> criteria = getGradingCriteriaBySection(section.getId());
        List<GradeBreakdown> breakdown = getGradeBreakdownByEnrollment(enrollmentId);
        float totalScore = 0;
        for (GradingCriteria criterion : criteria) {
            float score = 0;
            for (GradeBreakdown bd : breakdown) {
                if (bd.getCriteriaId() == criterion.getId()) {
                    score = bd.getScore();
                    break;
                }
            }
            totalScore += score * (criterion.getWeightage() / 100.0f);
        }
        return Math.min(totalScore, 100.0f);
    }
}