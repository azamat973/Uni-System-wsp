package main;

import main.controller.MainController;
import main.enumm.*;
import main.exception.CreditLimitException;
import main.exception.InvalidSupervisorException;
import main.exception.NotResearcherException;
import main.model.common.News;
import main.model.common.Request;
import main.model.course.Course;
import main.model.course.Lesson;
import main.model.course.Mark;
import main.model.course.Transcript;
import main.model.faculty.School;
import main.model.research.ResearchPaper;
import main.model.research.ResearchProject;
import main.model.research.Researcher;
import main.model.user.Admin;
import main.model.user.Manager;
import main.model.user.Student;
import main.model.user.Teacher;
import main.model.user.User;
import main.repository.Database;
import main.service.AttendanceService;
import main.service.NotificationService;
import main.service.ScheduleService;
import main.util.PaperComparators;
import main.util.ReportGenerator;
import main.util.SearchUtility;
import main.util.UserFactory;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * Scripted, non-interactive walkthrough of every major feature in the system.
 * Intended for one-shot demonstration during a code-review / defense session;
 * the live console UI lives in {@link MainController}.
 *
 * <p>Run with {@code java -cp build main.Main --demo}.
 */
public final class DemoScenario {

    private DemoScenario() {}

    public static void run(UrgencyLevel level) {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║      University Information System - Demo        ║");
        System.out.println("╚══════════════════════════════════════════════════╝\n");

        // ===== 1. Schools =====
        System.out.println("===== 1. CREATING SCHOOLS =====");
        School schoolIT = new School("School of IT");
        School schoolBS = new School("School of Business");
        System.out.println("Created: " + schoolIT);
        System.out.println("Created: " + schoolBS);

        // ===== 2. Users via Factory =====
        System.out.println("\n===== 2. CREATING USERS (Factory Pattern) =====");
        Teacher profSmith = UserFactory.createTeacher("20BXXXXXX", "p_shamoi@kbtu.kz", "kbtu_pakita1234",
                "Pakizar", "Shamoi", "Computer Science", 5000000, TeacherTitle.PROFESSOR, schoolIT);
        Teacher lectJones = UserFactory.createTeacher("20ABCDEFJ", "t_abildayeva@kbtu.kz", "123456",
                "Tamiris", "Abildayeva", "Computer Science", 3500000, TeacherTitle.SENIOR_LECTOR, schoolIT);
        Student student1 = UserFactory.createStudent("24B031622", "az_alipbek@kbtu.kz", "pass123", "Azamat", "Alipbek", 2, schoolIT);
        Student student2 = UserFactory.createStudent("24B034058", "il_tabyngaliev@kbtu.kz", "kbtu_1234", "Ilyas", "Tabyngaliev", 2, schoolIT);
        Student student3 = UserFactory.createStudent("26B186784", "b_kadyrov", "beka777", "Bekzhan", "Kadyrov", 1, schoolBS);
        Manager manager  = UserFactory.createManager("M1", "k_zhumasheva@kbtu.kz", "kbtu_12345",
                "Kymbat", "Zhumasheva", "OR Office", 450000, ManagerType.OR);
        Admin   admin    = UserFactory.createAdmin("A1", "m_manap@kbtu.kz", "merey20001",
                "Merey", "Manap", "IT Department", 400000);

        // ===== 3. Authentication =====
        System.out.println("\n===== 3. AUTHENTICATION =====");
        profSmith.login("p_shamoi@kbtu.kz", "kbtu_pakita1234");
        student1.login("az_alipbek@kbtu.kz", "pass123");
        student1.login("az_alipbek@kbtu.kz", "WRONG-PASSWORD");

        // ===== 4. Courses + Schedule =====
        System.out.println("\n===== 4. COURSE MANAGEMENT + SCHEDULE =====");
        Course oop  = new Course("CS201", "Object-Oriented Programming", 6, "CS",  2, Semester.FALL);
        Course db   = new Course("CS301", "Database",                    5, "CS",  2, Semester.FALL);
        Course algo = new Course("CS101", "Algorithms",                  4, "CS",  2, Semester.SPRING);
        Course math = new Course("MATH201", "Linear Algebra",            5, "CS",  1, Semester.SPRING);

        ScheduleService scheduleService = new ScheduleService();
        scheduleService.addLesson(oop, new Lesson(LessonType.LECTURE,  new Date(), "Room 301"));
        scheduleService.addLesson(oop, new Lesson(LessonType.PRACTICE, new Date(), "Lab 105"));
        scheduleService.addLesson(db,  new Lesson(LessonType.LECTURE,  new Date(), "Room 302"));

        manager.addCourse(oop);
        manager.assignCourse(profSmith, oop);
        manager.assignCourse(lectJones, oop);
        scheduleService.printSchedule(oop);

        // ===== 5. Credit-limit check =====
        System.out.println("\n===== 5. COURSE REGISTRATION (Credit Limit Check) =====");
        try {
            manager.approveRegistration(student1, oop);
            manager.approveRegistration(student1, db);
            manager.approveRegistration(student1, algo);
            System.out.println("Student1 total credits: " + student1.getTotalCredits());
            manager.approveRegistration(student1, math); // pushes over 21
            System.out.println("Student1 total credits after math: " + student1.getTotalCredits());
        } catch (CreditLimitException e) {
            System.out.println("EXCEPTION CAUGHT: " + e.getMessage());
        }

        try { manager.approveRegistration(student2, oop); }
        catch (CreditLimitException e) { System.out.println("EXCEPTION: " + e.getMessage()); }

        // ===== 6. Marks =====
        System.out.println("\n===== 6. PUTTING MARKS =====");
        Mark mark1 = new Mark(25, 28, 35, oop, student1);
        Mark mark2 = new Mark(20, 22, 30, db,  student1);
        Mark mark3 = new Mark(28, 30, 32, oop, student2);
        profSmith.putMark(student1, oop, mark1);
        profSmith.putMark(student1, db,  mark2);
        profSmith.putMark(student2, oop, mark3);

        // ===== 7. Transcript =====
        System.out.println("\n===== 7. TRANSCRIPT =====");
        student1.viewMarks();
        Transcript t = student1.getTranscript();
        System.out.println(t);

        // ===== 8. Teacher Mark Report =====
        System.out.println("\n===== 8. TEACHER MARK REPORT =====");
        System.out.println(profSmith.generateMarkReport(oop));

        // ===== 9. Attendance =====
        System.out.println("===== 9. ATTENDANCE  =====");
        AttendanceService attendanceService = new AttendanceService();
        attendanceService.markAttendance(oop, student1, new Date());
        attendanceService.markAttendance(oop, student1, new Date());
        attendanceService.markAttendance(oop, student2, new Date());
        System.out.println("Azamat attendance count: " + attendanceService.getAttendanceCount(oop, student1));
        System.out.println("Ilyas attendance count: "  + attendanceService.getAttendanceCount(oop, student2));
        System.out.println(attendanceService.getAttendanceReport(oop));

        // ===== 10. Research =====
        System.out.println("===== 10. RESEARCH =====");
        @SuppressWarnings("deprecation")
        ResearchPaper paper1 = new ResearchPaper("Deep Learning in NLP",
                Arrays.asList("J. Smith", "A. Lee"), "IEEE Trans.", 15, new Date(124, 2, 15),  45, "10.1109/paper1");
        @SuppressWarnings("deprecation")
        ResearchPaper paper2 = new ResearchPaper("AI in Education",
                Arrays.asList("J. Smith"),          "ACM Journal",  12, new Date(124, 8, 1),  23, "10.1145/paper2");
        @SuppressWarnings("deprecation")
        ResearchPaper paper3 = new ResearchPaper("Quantum Computing Basics",
                Arrays.asList("J. Smith", "B. Wilson"), "Nature",  20, new Date(123, 5, 10), 120, "10.1038/paper3");
        profSmith.addResearchPaper(paper1);
        profSmith.addResearchPaper(paper2);
        profSmith.addResearchPaper(paper3);
        schoolIT.addResearcher(profSmith);

        System.out.println("Prof. Pakita h-index: " + profSmith.getHIndex());
        System.out.println("\nPapers sorted by citations (Strategy - byCitations):");
        profSmith.printPapers(PaperComparators.byCitations());
        System.out.println("\nPapers sorted by date (Strategy - byDate):");
        profSmith.printPapers(PaperComparators.byDate());

        // ===== 11. Research Project =====
        System.out.println("\n===== 11. RESEARCH PROJECT =====");
        ResearchProject project = new ResearchProject("AI for University Systems");
        try {
            project.addParticipant(profSmith);
            student2.initResearchProfile();
            schoolIT.addResearcher(student2);
            project.addParticipant(student2);
        } catch (NotResearcherException e) {
            System.out.println("EXCEPTION: " + e.getMessage());
        }
        System.out.println(project);

        // ===== 12. Supervisor Validation =====
        System.out.println("\n===== 12. SUPERVISOR VALIDATION =====");
        try { student2.setSupervisor(profSmith); }
        catch (InvalidSupervisorException e) { System.out.println("EXCEPTION: " + e.getMessage()); }

        lectJones.initResearchProfile();
        @SuppressWarnings("deprecation")
        ResearchPaper smallPaper = new ResearchPaper("Small Study",
                Arrays.asList("A. Azamat"), "Local Journal", 5, new Date(2026, 0, 1), 1, "10.1234/small");
        lectJones.addResearchPaper(smallPaper);
        System.out.println("Lect. Azamat h-index: " + lectJones.getHIndex());

        // Force 4th year so the h-index rule kicks in.
        student2.setYearOfStudy(4);
        try { student2.setSupervisor(lectJones); }
        catch (InvalidSupervisorException e) { System.out.println("EXCEPTION CAUGHT: " + e.getMessage()); }

        // ===== 13. Top Researcher =====
        System.out.println("\n===== 13. TOP RESEARCHER =====");
        Researcher topInSchool = manager.getTopResearcher(schoolIT);
        if (topInSchool != null) System.out.println("Top in " + schoolIT.getName() + ": " + ((User) topInSchool).getName());
        Researcher topOverall = manager.getTopResearcherOfYear();
        if (topOverall != null) System.out.println("Top overall: " + ((User) topOverall).getName());

        // ===== 14. All University Papers =====
        System.out.println("\n===== 14. ALL UNIVERSITY PAPERS =====");
        Database.getInstance().printAllPapers(PaperComparators.byCitations());

        // ===== 15. Search =====
        System.out.println("\n===== 15. SEARCH (Regex - Bonus) =====");
        System.out.println("Search users matching 'ali.*':");
        for (User u : SearchUtility.searchUsersByName("ali.*")) System.out.println("  Found: " + u);
        System.out.println("Search courses matching 'object.*':");
        for (Course c : SearchUtility.searchCoursesByName("object.*")) System.out.println("  Found: " + c);
        System.out.println("Search papers matching 'deep.*':");
        for (ResearchPaper p : SearchUtility.searchPapersByTitle("deep.*")) System.out.println("  Found: " + p);

        // ===== 16. Messaging =====
        System.out.println("\n===== 16. MESSAGING =====");
        profSmith.sendMessage(lectJones, "Please review the exam questions.");
        lectJones.sendComplaint("Projector in Room 301 is broken.",level);

        // ===== 17. Rate Teacher =====
        System.out.println("\n===== 17. RATE TEACHER =====");
        student1.rateTeacher(profSmith, 9);
        student2.rateTeacher(profSmith, 10);
        System.out.println("Prof. Pakita rating: " + String.format("%.1f", profSmith.getRating()));

        // ===== 18. News =====
        System.out.println("\n===== 18. NEWS =====");
        News news = new News("Registration Open", "Spring 2025 registration is now open!", manager);
        manager.manageNews(news);

        // ===== 19. Requests =====
        System.out.println("\n===== 19. REQUESTS =====");
        Request req = new Request(profSmith, "Request for new lab equipment");
        manager.addRequest(req);
        System.out.println("Before signing: " + req);
        req.sign("Dean");
        System.out.println("After signing: " + req);

        // ===== 20. Admin Operations =====
        System.out.println("\n===== 20. ADMIN OPERATIONS =====");
        Student tempStudent = new Student("25B081234", "temp", "pass", "Temp", "User", 1, schoolBS);
        admin.addUser(tempStudent);
        admin.removeUser(tempStudent);
        admin.viewLogFiles();

        // ===== 21. Notifications (Observer) =====
        System.out.println("\n===== 21. NOTIFICATIONS (Observer Pattern) =====");
        NotificationService ns = new NotificationService();
        ns.subscribe(student1);
        ns.subscribe(student2);
        ns.subscribe(profSmith);
        ns.notifySubscribers("New course 'Machine Learning' has been added!");

        // ===== 22. Full Report =====
        System.out.println("\n===== 22. FULL UNIVERSITY REPORT (Bonus) =====");
        System.out.println(ReportGenerator.generateFullReport());

        // ===== 23. Students Sorted =====
        System.out.println("===== 23. STUDENTS SORTED BY GPA =====");
        List<Student> sorted = manager.viewStudentsSorted(Comparator.comparingDouble(Student::getGpa).reversed());
        for (Student s : sorted) System.out.println("  " + s);

        // ===== 24. Logout =====
        System.out.println("\n===== 24. LOGOUT =====");
        profSmith.logout();
        student1.logout();

        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║      Demo completed successfully!                ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
    }
}
