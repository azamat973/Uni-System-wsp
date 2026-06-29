package main.controller;

import main.View.ConsoleView;
import main.View.MenuView;
import main.enumm.Semester;
import main.exception.InvalidSupervisorException;
import main.model.common.News;
import main.model.course.Course;
import main.model.course.Mark;
import main.model.research.ResearchPaper;
import main.model.research.ResearchProject;
import main.model.user.Student;
import main.model.user.Teacher;
import main.model.user.User;
import main.repository.Database;
import main.service.AttendanceService;
import main.service.CourseService;
import main.service.RegistrationService;
import main.service.UserService;
import main.util.SearchUtility;

import java.util.*;

/**
 * Interactive controller for an authenticated {@link Student}.
 * Exposes registration, marks, transcript, rating, supervisor selection,
 * research, attendance, inbox and search.
 */
public class StudentController {
    private final Student student;
    private final CourseService       courseService = new CourseService();
    private final RegistrationService regService    = Database.getInstance().getRegistrationService();
    private final UserService         userService   = new UserService();
    /**
     * The attendance service used to *display* attendance is shared across the
     * application instance via this static field. Teachers mark attendance into
     * the same instance, so students see real data.
     */
    public static AttendanceService attendanceService = new AttendanceService();

    public StudentController(Student student) { this.student = student; }

    public void run() {
        boolean running = true;
        while (running) {
            MenuView.showStudentMenu(student.getName());
            int choice = ConsoleView.getIntInput("Choose");
            switch (choice) {
                case 1:  viewAvailableCourses();       break;
                case 2:  requestRegistration();        break;
                case 3:  viewMyCourses();              break;
                case 4:  viewMarks();                  break;
                case 5:  viewTranscript();             break;
                case 6:  rateTeacher();                break;
                case 7:  viewTeacherInfo();            break;
                case 8:  setSupervisor();              break;
                case 9:  viewResearch();               break;
                case 10: addResearchPaper();           break;
                case 11: viewAttendance();             break;
                case 12: viewNews();                   break;
                case 13: viewInbox();                  break;
                case 14: search();                     break;
                case 15: case 0:
                    student.logout();
                    running = false;
                    break;
                default: ConsoleView.printError("Invalid option.");
            }
        }
    }

    // ---------------- Courses ----------------

    private void viewAvailableCourses() {
        ConsoleView.printHeader("Available Courses");
        List<Course> all = courseService.getAllCourses();
        if (all.isEmpty()) { ConsoleView.print("(no courses)"); return; }
        for (Course c : all) ConsoleView.print("  " + c);
    }

    private void viewMyCourses() {
        ConsoleView.printHeader("My Courses (total credits: " + student.getTotalCredits() + "/21)");
        if (student.getCourses().isEmpty()) { ConsoleView.print("(none yet)"); return; }
        for (Course c : student.getCourses()) ConsoleView.print("  " + c);
    }

    private void requestRegistration() {
        viewAvailableCourses();
        String id = ConsoleView.getInput("Course ID to register for");
        Course course = courseService.findById(id);
        if (course == null) { ConsoleView.printError("Course not found."); return; }
        if (student.getCourses().contains(course)) {
            ConsoleView.printError("You are already registered for this course.");
            return;
        }
        regService.requestEnrollment(student, course, course.getSemester());
        ConsoleView.printSuccess("Request submitted. A manager will approve it shortly.");
    }

    // ---------------- Marks / transcript ----------------

    private void viewMarks() {
        ConsoleView.printHeader("My Marks");
        List<Mark> marks = student.getMarks();
        if (marks.isEmpty()) { ConsoleView.print("(no marks yet)"); return; }
        for (Mark m : marks) ConsoleView.print("  " + m);
        ConsoleView.print("Current GPA (4.0 scale): " + String.format("%.2f", student.getGpa()));
    }

    private void viewTranscript() {
        ConsoleView.print(student.getTranscript().toString());
    }

    // ---------------- Teacher rating ----------------

    private void rateTeacher() {
        Set<Teacher> myTeachers = new LinkedHashSet<>();
        for (Course c : student.getCourses()) myTeachers.addAll(c.getInstructors());
        if (myTeachers.isEmpty()) { ConsoleView.print("You have no teachers to rate yet."); return; }
        List<Teacher> list = new ArrayList<>(myTeachers);
        String[] labels = list.stream().map(Teacher::getInfo).toArray(String[]::new);
        int idx = ConsoleView.chooseFromList("Pick a teacher to rate", labels);
        if (idx == 0) return;
        int rate = (int) ConsoleView.getDoubleInRange("Your rating", 1, 10);
        student.rateTeacher(list.get(idx - 1), rate);
    }

    private void viewTeacherInfo() {
        Set<Teacher> myTeachers = new LinkedHashSet<>();
        for (Course c : student.getCourses()) myTeachers.addAll(c.getInstructors());
        if (myTeachers.isEmpty()) { ConsoleView.print("No teachers yet."); return; }
        for (Teacher t : myTeachers) ConsoleView.print("  " + t.getInfo());
    }

    // ---------------- Supervisor / research ----------------

    private void setSupervisor() {
        if (student.getYearOfStudy() != 4) {
            ConsoleView.printError("Only 4th-year students may set a supervisor.");
            return;
        }
        List<Teacher> teachers = userService.getAllTeachers();
        if (teachers.isEmpty()) { ConsoleView.print("No teachers available."); return; }
        String[] labels = teachers.stream()
                .map(t -> t.getInfo() + " | h-index=" + t.getHIndex())
                .toArray(String[]::new);
        int idx = ConsoleView.chooseFromList("Pick a supervisor", labels);
        if (idx == 0) return;
        try {
            student.setSupervisor(teachers.get(idx - 1));
            ConsoleView.printSuccess("Supervisor set.");
        } catch (InvalidSupervisorException e) {
            ConsoleView.printError(e.getMessage());
        }
    }

    private void viewResearch() {
        ConsoleView.printHeader("Research");
        List<ResearchPaper> papers = student.getResearchPapers();
        if (papers.isEmpty()) ConsoleView.print("Papers: (none — you are not yet a researcher)");
        else {
            ConsoleView.print("Papers:");
            for (ResearchPaper p : papers) ConsoleView.print("  " + p);
            ConsoleView.print("h-index: " + student.getHIndex());
        }
        List<ResearchProject> projects = student.getResearchProjects();
        if (!projects.isEmpty()) {
            ConsoleView.print("Projects:");
            for (ResearchProject pr : projects) ConsoleView.print("  " + pr);
        }
    }

    private void addResearchPaper() {
        student.initResearchProfile();
        String title   = ConsoleView.getInput("Title");
        String journal = ConsoleView.getInput("Journal");
        int    pages   = ConsoleView.getIntInput("Pages");
        int    cit     = ConsoleView.getIntInput("Citations");
        ResearchPaper p = new ResearchPaper(
                title, Arrays.asList(student.getName() + " " + student.getSurname()),
                journal, pages, new Date(), cit,
                "10.0000/" + Math.abs(title.hashCode()));
        student.addResearchPaper(p);
        ConsoleView.printSuccess("Paper added. h-index is now " + student.getHIndex() + ".");
    }

    // ---------------- Attendance ----------------

    private void viewAttendance() {
        ConsoleView.printHeader("My Attendance");
        if (student.getCourses().isEmpty()) { ConsoleView.print("No courses."); return; }
        for (Course c : student.getCourses()) {
            int n = attendanceService.getAttendanceCount(c, student);
            int total = c.getLessons().size();
            ConsoleView.print(String.format("  %s: %d / %d lessons", c.getName(), n, total));
        }
    }

    // ---------------- News / inbox ----------------

    private void viewNews() {
        ConsoleView.printHeader("Public News");
        List<News> news = Database.getInstance().getNews();
        if (news.isEmpty()) { ConsoleView.print("(no news)"); return; }
        for (News n : news) ConsoleView.print("  • " + n.getTitle() + " — " + n.getContent());
    }

    private void viewInbox() {
        ConsoleView.printHeader("My Inbox");
        ConsoleView.print("(students do not receive messages in this build — coming soon)");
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

    @SuppressWarnings("unused")
    private Semester pickSemester() {
        String[] labels = {"FALL", "SPRING"};
        int c = ConsoleView.chooseFromList("Semester", labels);
        if (c == 0) return Semester.FALL;
        return Semester.valueOf(labels[c - 1]);
    }
}
