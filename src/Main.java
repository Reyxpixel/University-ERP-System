import db.AuthDB;
import db.erpDB;
import model.Course;
import model.Section;
import model.Student;
import model.Instructor;
import model.Enrollment;
import service.AuthService;
import ui.LoginScreen;
import java.util.List;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        AuthDB.init();
        erpDB erpDb = new erpDB();

        erpDb.clearAllData();
        AuthDB.clearAllUsers();
        AuthService.register("admin1", "adminpass", "admin");

        AuthService.register("inst1", "instpass", "instructor");
        erpDb.addInstructor("Dr. Robert", "inst1@iiitd.ac.in", "Computer Science");
        AuthService.register("inst2", "instpass", "instructor");
        erpDb.addInstructor("Dr. Sarah Patel", "inst2@iiitd.ac.in", "Electronics");
        AuthService.register("inst3", "instpass", "instructor");
        erpDb.addInstructor("Dr. Hehe Jackson", "inst3@iiitd.ac.in", "Mathematics");
        AuthService.register("inst4", "instpass", "instructor");
        erpDb.addInstructor("Dr. Pragma Davis", "inst4@iiitd.ac.in", "Physics");
        AuthService.register("inst5", "instpass", "instructor");
        erpDb.addInstructor("Dr. Callie Wilson", "inst5@iiitd.ac.in", "Mechanical Engineering");
        AuthService.register("inst6", "instpass", "instructor");
        erpDb.addInstructor("Dr. Albert Vanderboom", "inst6@iiitd.ac.in", "Computer Science");

        AuthService.register("stu1", "stupass", "student");
        erpDb.addStudent("Pratyush Kumar", "stu1@iiitd.ac.in", "CSE");
        AuthService.register("stu2", "stupass", "student");
        erpDb.addStudent("Matt Smith", "stu2@iiitd.ac.in", "ECE");
        AuthService.register("stu3", "stupass", "student");
        erpDb.addStudent("Sai Krishnan", "stu3@iiitd.ac.in", "CSE");
        AuthService.register("stu4", "stupass", "student");
        erpDb.addStudent("Bob Moss", "stu4@iiitd.ac.in", "MT");
        AuthService.register("stu5", "stupass", "student");
        erpDb.addStudent("Charlie Kirk", "stu5@iiitd.ac.in", "CSE");
        AuthService.register("stu6", "stupass", "student");
        erpDb.addStudent("Joseph Stalin", "stu6@iiitd.ac.in", "ECE");
        AuthService.register("stu7", "stupass", "student");
        erpDb.addStudent("Ben Patel", "stu7@iiitd.ac.in", "CSE");
        AuthService.register("stu8", "stupass", "student");
        erpDb.addStudent("Mike Hawk", "stu8@iiitd.ac.in", "ECE");
        AuthService.register("stu9", "stupass", "student");
        erpDb.addStudent("Anakin Skywalker", "stu9@iiitd.ac.in", "CSD");
        AuthService.register("stu10", "stupass", "student");
        erpDb.addStudent("Gianluigi Buffon", "stu10@iiitd.ac.in", "MT");
        AuthService.register("stu11", "stupass", "student");
        erpDb.addStudent("Ivan Petrov", "stu11@iiitd.ac.in", "CSE");
        AuthService.register("stu12", "stupass", "student");
        erpDb.addStudent("Marjorie Stevens", "stu12@iiitd.ac.in", "PHD");
        AuthService.register("stu13", "stupass", "student");
        erpDb.addStudent("Kevin Hart", "stu13@iiitd.ac.in", "CSE");
        AuthService.register("stu14", "stupass", "student");
        erpDb.addStudent("Iker Casillas", "stu14@iiitd.ac.in", "MT");
        AuthService.register("stu15", "stupass", "student");
        erpDb.addStudent("Pepe Chowdhury", "stu15@iiitd.ac.in", "EVE");
        AuthService.register("stu16", "stupass", "student");
        erpDb.addStudent("Zeke Zimmon", "stu16@iiitd.ac.in", "ECE");
        AuthService.register("stu17", "stupass", "student");
        erpDb.addStudent("Krishna Dere", "stu17@iiitd.ac.in", "CSE");
        AuthService.register("stu18", "stupass", "student");
        erpDb.addStudent("Lord Farquad", "stu18@iiitd.ac.in", "ECE");
        AuthService.register("stu19", "stupass", "student");
        erpDb.addStudent("Quinn Fabray", "stu19@iiitd.ac.in", "CSE");
        AuthService.register("stu20", "stupass", "student");
        erpDb.addStudent("Reyansh Bansal", "stu20@iiitd.ac.in", "ME");
        AuthService.register("saksham24493", "Sakai@2809", "student");
        erpDb.addStudent("Saksham Madan", "saksham24493@iiitd.ac.in", "CSD");

        String[] courseCodes = {
            "CS101", "CS201", "CS301", "CS401", "CS501",
            "ECE101", "ECE201", "MATH101", "PHY101", "ME101"
        };
        String[] courseTitles = {
            "Introduction to Programming", "Data Structures", "Algorithms", "Database Systems", "Machine Learning",
            "Digital Circuits", "Signal Processing", "Linear Algebra", "Multivariate Calculus", "Thermodynamics"
        };
        int[] credits = {4, 4, 3, 4, 3, 4, 3, 3, 4, 3};
        for (int i = 0; i < 10; i++) {
            erpDb.addCourse(courseCodes[i], courseTitles[i], credits[i]);
        }
        List<Course> courses = erpDb.getAllCourses();
        List<Instructor> instructors = erpDb.getAllInstructors();
        List<Student> students = erpDb.getAllStudents();
        Random random = new Random(42);

        String[] sectionNames = {"Section A", "Section B"};
        String[] rooms = {"C201", "C102", "C101", "C11", "C01", "C12", "B105", "A106", "B209", "B210"};
        String[] timetables = {
            "Mon 09:30-11:00, Wed 09:30-11:00",
            "Tue 15:00-16:30, Thu 15:00-16:30",
            "Mon 14:00-16:00, Wed 14:00-16:00",
            "Tue 10:00-11:00, Thu 10:00-11:00",
            "Mon 14:00-15:00, Wed 14:00-15:00"
        };
        for (Course course : courses) {
            int instructorIndex = random.nextInt(instructors.size());
            Instructor instructor = instructors.get(instructorIndex);
            for (String sectionName : sectionNames) {
                int capacity = 30 + random.nextInt(21);
                String room = rooms[random.nextInt(rooms.length)];
                String timetable = timetables[random.nextInt(timetables.length)];
                erpDb.addSection(course.getId(), instructor.getId(), sectionName, capacity, room, timetable);
            }
        }
        List<Section> allSections = erpDb.getAllSections();
        for (Student student : students) {
            int numEnrollments = 3 + random.nextInt(4);
            for (int i = 0; i < numEnrollments && i < allSections.size(); i++) {
                Section section = allSections.get(random.nextInt(allSections.size()));
                if (erpDb.createEnrollment(student.getId(), section.getId())) {
                    List<Enrollment> studentEnrollments = erpDb.getEnrollmentsByStudent(student.getId());
                    Enrollment enrollment = null;
                    for (Enrollment e : studentEnrollments) {
                        if (e.getSectionId() == section.getId()) {
                            enrollment = e;
                            break;
                        }
                    }
                    if (enrollment != null) {
                        double quiz = 15 + random.nextDouble() * 10;
                        double midterm = 20 + random.nextDouble() * 15;
                        double finalExam = 30 + random.nextDouble() * 20;
                        double total = quiz + midterm + finalExam;
                        double sgpa = (total / 100.0) * 10.0;
                        if (sgpa > 10.0) sgpa = 10.0;
                        erpDb.createOrUpdateGrade(enrollment.getId(), (float)sgpa);
                    }
                }
            }
        }
        new LoginScreen().setVisible(true);
    }
}
