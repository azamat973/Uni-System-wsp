package main.controller;

import main.View.ConsoleView;
import main.View.MenuView;
import main.enumm.UrgencyLevel;
import main.model.common.Message;
import main.model.course.Course;
import main.model.course.Mark;
import main.model.research.ResearchPaper;
import main.model.user.Employee;
import main.model.user.Student;
import main.model.user.Teacher;
import main.model.user.User;
import main.service.MarkService;
import main.service.ReportService;
import main.service.ResearchService;
import main.util.PaperComparators;
import main.util.SearchUtility;

import java.util.*;

/**
 * Interactive controller for an authenticated {@link Teacher}.
 * Allows the teacher to inspect their courses, post marks, manage attendance,
 * exchange messages, file complaints, and maintain their research record.
 */
public class TeacherController {
    private final Teacher teacher;
    private final MarkService     markService     = new MarkService();
    private final ReportService   reportService   = new ReportService();
    private final ResearchService researchService = new ResearchService();

    public TeacherController(Teacher teacher) { this.teacher = teacher; }

    public void run() {
        boolean running = true;
        while (running) {
            MenuView.showTeacherMenu(teacher.getName());
            int choice = ConsoleView.getIntInput("Choose");
            switch (choice) {
                case 1:  viewCourses();           break;
                case 2:  viewStudentsInCourse();  break;
                case 3:  putMarks();              break;
                case 4:  generateMarkReport();    break;
                case 5:  markAttendance();        break;
                case 6:  attendanceReport();      break;
                case 7:  sendMessage();           break;
                case 8:  viewInbox();             break;
                case 9:  sendComplaint();         break;
                case 10: viewPapers();            break;
                case 11: addPaper();              break;
                case 12: showHIndex();            break;
                case 13: search();                break;
                case 14: case 0:
                    teacher.logout();
                    running = false;
                    break;
                default: ConsoleView.printError("Invalid option.");
            }
        }
    }

    // ---------------- Courses ----------------

    private void viewCourses() {
        ConsoleView.printHeader("My Courses");
        if (teacher.viewCourses().isEmpty()) { ConsoleView.print("(none)"); return; }
        for (Course c : teacher.viewCourses()) ConsoleView.print("  " + c);
    }

    /** Prompt the teacher to choose one of their assigned courses. Null if cancelled. */
    private Course pickCourse() {
        List<Course> mine = teacher.viewCourses();
        if (mine.isEmpty()) { ConsoleView.print("You have no assigned courses."); return null; }
        String[] labels = mine.stream().map(Course::toString).toArray(String[]::new);
        int idx = ConsoleView.chooseFromList("Pick a course", labels);
        return idx == 0 ? null : mine.get(idx - 1);
    }

    private void viewStudentsInCourse() {
        Course c = pickCourse();
        if (c == null) return;
        ConsoleView.printHeader("Students in " + c.getName());
        if (c.getStudents().isEmpty()) { ConsoleView.print("(no enrolled students)"); return; }
        for (Student s : c.getStudents()) ConsoleView.print("  " + s);
    }

    // ---------------- Marks ----------------

    private void putMarks() {
        Course c = pickCourse();
        if (c == null) return;
        if (c.getStudents().isEmpty()) { ConsoleView.print("No students in this course."); return; }

        String[] labels = c.getStudents().stream().map(User::toString).toArray(String[]::new);
        int idx = ConsoleView.chooseFromList("Pick a student to grade", labels);
        if (idx == 0) return;
        Student s = c.getStudents().get(idx - 1);

        double att1 = ConsoleView.getDoubleInRange("First attestation",  0, 30);
        double att2 = ConsoleView.getDoubleInRange("Second attestation", 0, 30);
        double fin  = ConsoleView.getDoubleInRange("Final exam",         0, 40);
        markService.putMark(teacher, s, c, att1, att2, fin);
    }

    private void generateMarkReport() {
        Course c = pickCourse();
        if (c == null) return;
        ConsoleView.print(teacher.generateMarkReport(c));
        ConsoleView.print(reportService.generateCourseReport(c));
    }

    // ---------------- Attendance ----------------

    private void markAttendance() {
        Course c = pickCourse();
        if (c == null) return;
        if (c.getStudents().isEmpty()) { ConsoleView.print("No students."); return; }
        Date today = new Date();
        ConsoleView.print("Marking attendance for " + c.getName() + " on " + today + ":");
        for (Student s : c.getStudents()) {
            if (ConsoleView.getYesNo("  " + s.getName() + " " + s.getSurname() + " — present?")) {
                StudentController.attendanceService.markAttendance(c, s, today);
            }
        }
    }

    private void attendanceReport() {
        Course c = pickCourse();
        if (c == null) return;
        ConsoleView.print(StudentController.attendanceService.getAttendanceReport(c));
    }

    // ---------------- Messaging ----------------

    private void sendMessage() {
        List<User> all = main.repository.Database.getInstance().getUsers();
        List<Employee> recipients = new ArrayList<>();
        for (User u : all) if (u instanceof Employee && !u.equals(teacher)) recipients.add((Employee) u);
        if (recipients.isEmpty()) { ConsoleView.print("No recipients."); return; }
        String[] labels = recipients.stream().map(User::toString).toArray(String[]::new);
        int idx = ConsoleView.chooseFromList("Send to", labels);
        if (idx == 0) return;
        String text = ConsoleView.getInput("Message");
        teacher.sendMessage(recipients.get(idx - 1), text);
    }

    private void viewInbox() {
        ConsoleView.printHeader("Inbox");
        if (teacher.getInbox().isEmpty()) { ConsoleView.print("(empty)"); return; }
        for (Message m : teacher.getInbox()) ConsoleView.print("  " + m);
    }

    private void sendComplaint() {
        String desc = ConsoleView.getInput("Describe the issue");
        String[] urg = {"LOW", "MEDIUM", "HIGH"};
        int idx = ConsoleView.chooseFromList("Urgency", urg);
        if (idx == 0) return;
        UrgencyLevel level;
        try { level = UrgencyLevel.valueOf(urg[idx - 1]); }
        catch (IllegalArgumentException e) { level = UrgencyLevel.MEDIUM; }
        teacher.sendComplaint(desc, level);
    }

    // ---------------- Research ----------------

    private void viewPapers() {
        String[] opts = {"by citations (desc)", "by date (desc)"};
        int c = ConsoleView.chooseFromList("Sort papers", opts);
        if (c == 0) return;
        if (c == 1) teacher.printPapers(PaperComparators.byCitations());
        else        teacher.printPapers(PaperComparators.byDate());
    }

    private void addPaper() {
        String title   = ConsoleView.getInput("Title");
        String journal = ConsoleView.getInput("Journal");
        int    pages   = ConsoleView.getIntInput("Pages");
        int    cit     = ConsoleView.getIntInput("Citations");
        ResearchPaper p = new ResearchPaper(
                title, Arrays.asList(teacher.getName() + " " + teacher.getSurname()),
                journal, pages, new Date(), cit,
                "10.0000/" + Math.abs(title.hashCode()));
        researchService.addPaper(teacher, p);
    }

    private void showHIndex() {
        ConsoleView.print(teacher.getName() + "'s h-index: " + teacher.getHIndex());
    }

    // ---------------- Search ----------------

    private void search() {
        String[] opts = {"Search users by name", "Search courses by name", "Search papers by title"};
        int c = ConsoleView.chooseFromList("Search", opts);
        if (c == 0) return;
        String pattern = ConsoleView.getInput("Regex pattern");
        switch (c) {
            case 1:
                for (User u : SearchUtility.searchUsersByName(pattern))
                    ConsoleView.print("  " + u);
                break;
            case 2:
                for (Course co : SearchUtility.searchCoursesByName(pattern))
                    ConsoleView.print("  " + co);
                break;
            case 3:
                for (ResearchPaper p : SearchUtility.searchPapersByTitle(pattern))
                    ConsoleView.print("  " + p);
                break;
        }
    }
}
