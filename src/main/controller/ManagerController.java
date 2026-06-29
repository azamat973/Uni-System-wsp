package main.controller;

import main.View.ConsoleView;
import main.View.MenuView;
import main.enumm.Semester;
import main.exception.CreditLimitException;
import main.model.common.News;
import main.model.common.Request;
import main.model.course.Course;
import main.model.course.Enrollment;
import main.model.faculty.School;
import main.model.research.ResearchPaper;
import main.model.research.Researcher;
import main.model.user.Manager;
import main.model.user.Student;
import main.model.user.Teacher;
import main.model.user.User;
import main.repository.Database;
import main.service.CourseService;
import main.service.RegistrationService;
import main.service.ReportService;
import main.service.ResearchService;
import main.service.UserService;
import main.util.PaperComparators;
import main.util.SearchUtility;

import java.util.*;

/**
 * Interactive controller for an authenticated {@link Manager}.
 * Handles registration approvals, course creation/assignment, reports, news,
 * requests, researcher rankings and search.
 */
public class ManagerController {
    private final Manager manager;
    private final CourseService       courseService   = new CourseService();
    private final RegistrationService regService      = Database.getInstance().getRegistrationService();
    private final ReportService       reportService   = new ReportService();
    private final ResearchService     researchService = new ResearchService();
    private final UserService         userService     = new UserService();

    public ManagerController(Manager manager) { this.manager = manager; }

    public void run() {
        boolean running = true;
        while (running) {
            MenuView.showManagerMenu(manager.getName());
            int choice = ConsoleView.getIntInput("Choose");
            switch (choice) {
                case 1:  viewPending();           break;
                case 2:  approveRegistration();   break;
                case 3:  rejectRegistration();    break;
                case 4:  addCourse();             break;
                case 5:  assignCourse();          break;
                case 6:  createReport();          break;
                case 7:  publishNews();           break;
                case 8:  viewAllNews();           break;
                case 9:  manageRequests();        break;
                case 10: viewStudentsSorted();    break;
                case 11: viewTeachersSorted();    break;
                case 12: topResearcherInSchool(); break;
                case 13: topResearcherOverall();  break;
                case 14: allUniversityPapers();   break;
                case 15: search();                break;
                case 16: case 0:
                    manager.logout();
                    running = false;
                    break;
                default: ConsoleView.printError("Invalid option.");
            }
        }
    }

    // ---------------- Registration approvals ----------------

    private void viewPending() {
        ConsoleView.printHeader("Pending Registration Requests");
        List<Enrollment> pending = regService.getPendingEnrollments();
        if (pending.isEmpty()) { ConsoleView.print("(none)"); return; }
        for (int i = 0; i < pending.size(); i++)
            ConsoleView.print("  " + (i + 1) + ". " + pending.get(i));
    }

    private Enrollment pickPending() {
        List<Enrollment> pending = regService.getPendingEnrollments();
        if (pending.isEmpty()) { ConsoleView.print("No pending requests."); return null; }
        String[] labels = pending.stream().map(Enrollment::toString).toArray(String[]::new);
        int idx = ConsoleView.chooseFromList("Pick a request", labels);
        return idx == 0 ? null : pending.get(idx - 1);
    }

    private void approveRegistration() {
        Enrollment e = pickPending();
        if (e == null) return;
        try { regService.approveEnrollment(e); ConsoleView.printSuccess("Approved."); }
        catch (CreditLimitException ex) { ConsoleView.printError(ex.getMessage()); }
    }

    private void rejectRegistration() {
        Enrollment e = pickPending();
        if (e == null) return;
        // Simply remove from the pending list — the underlying service exposes the live list.
        regService.getAllEnrollments().remove(e);
        ConsoleView.printSuccess("Request rejected and removed.");
    }

    // ---------------- Course management ----------------

    private void addCourse() {
        String id   = ConsoleView.getInput("Course ID (e.g. CS401)");
        if (courseService.findById(id) != null) {
            ConsoleView.printError("Course with this ID already exists.");
            return;
        }
        String name = ConsoleView.getInput("Course name");
        int credits = (int) ConsoleView.getDoubleInRange("Credits", 1, 8);
        String major = ConsoleView.getInput("Major code (e.g. CS)");
        int year     = (int) ConsoleView.getDoubleInRange("Year of study", 1, 4);
        String[] sem = {"FALL", "SPRING"};
        int s = ConsoleView.chooseFromList("Semester", sem);
        Semester semester = s == 0 ? Semester.FALL : Semester.valueOf(sem[s - 1]);
        Course course = new Course(id, name, credits, major, year, semester);
        manager.addCourse(course);
        ConsoleView.printSuccess("Course created.");
    }

    private void assignCourse() {
        List<Course> courses = courseService.getAllCourses();
        if (courses.isEmpty()) { ConsoleView.print("No courses to assign."); return; }
        String[] cLabels = courses.stream().map(Course::toString).toArray(String[]::new);
        int cIdx = ConsoleView.chooseFromList("Pick a course", cLabels);
        if (cIdx == 0) return;
        Course course = courses.get(cIdx - 1);

        List<Teacher> teachers = userService.getAllTeachers();
        if (teachers.isEmpty()) { ConsoleView.print("No teachers in the system."); return; }
        String[] tLabels = teachers.stream().map(Teacher::getInfo).toArray(String[]::new);
        int tIdx = ConsoleView.chooseFromList("Pick a teacher", tLabels);
        if (tIdx == 0) return;
        manager.assignCourse(teachers.get(tIdx - 1), course);
        ConsoleView.printSuccess("Assignment done.");
    }

    private void createReport() {
        ConsoleView.print(reportService.generateAcademicReport());
    }

    // ---------------- News ----------------

    private void publishNews() {
        String title   = ConsoleView.getInput("News title");
        String content = ConsoleView.getInput("Content");
        manager.manageNews(new News(title, content, manager));
        ConsoleView.printSuccess("News published.");
    }

    private void viewAllNews() {
        ConsoleView.printHeader("All News");
        List<News> news = Database.getInstance().getNews();
        if (news.isEmpty()) { ConsoleView.print("(none)"); return; }
        for (News n : news) {
            ConsoleView.print(" • " + n.getTitle() + " — " + n.getContent());
            ConsoleView.print("   (" + n.getAuthor().getName() + ", " + n.getDate() + ")");
        }
    }

    // ---------------- Requests ----------------

    private void manageRequests() {
        List<Request> reqs = Database.getInstance().getRequests();
        if (reqs.isEmpty()) {
            ConsoleView.print("No requests in the system.");
            if (ConsoleView.getYesNo("Create a sample request for yourself?")) {
                String desc = ConsoleView.getInput("Description");
                Request r = new Request(manager, desc);
                manager.addRequest(r);
            }
            return;
        }
        ConsoleView.printHeader("Requests");
        for (Request r : reqs) ConsoleView.print("  " + r);
        if (ConsoleView.getYesNo("Sign the next unsigned request?")) {
            for (Request r : reqs) {
                if (!r.isSigned()) {
                    r.sign(manager.getName());
                    ConsoleView.printSuccess("Signed: " + r);
                    return;
                }
            }
            ConsoleView.print("(all requests are already signed)");
        }
    }

    // ---------------- Sorted lists ----------------

    private void viewStudentsSorted() {
        ConsoleView.printHeader("Students sorted by GPA (desc)");
        List<Student> students = manager.viewStudentsSorted(Comparator.comparingDouble(Student::getGpa).reversed());
        if (students.isEmpty()) { ConsoleView.print("(no students)"); return; }
        for (Student s : students) ConsoleView.print("  " + s);
    }

    private void viewTeachersSorted() {
        ConsoleView.printHeader("Teachers sorted by rating (desc)");
        List<Teacher> teachers = manager.viewTeachersSorted(
                Comparator.comparingDouble(Teacher::getRating).reversed());
        if (teachers.isEmpty()) { ConsoleView.print("(no teachers)"); return; }
        for (Teacher t : teachers) ConsoleView.print("  " + t.getInfo());
    }

    // ---------------- Researchers ----------------

    private void topResearcherInSchool() {
        // Collect all distinct schools from registered teachers/students.
        Set<School> schools = new LinkedHashSet<>();
        for (User u : Database.getInstance().getUsers()) {
            if (u instanceof Teacher && ((Teacher) u).getSchool() != null) schools.add(((Teacher) u).getSchool());
            else if (u instanceof Student && ((Student) u).getSchool() != null) schools.add(((Student) u).getSchool());
        }
        if (schools.isEmpty()) { ConsoleView.print("No schools registered."); return; }
        List<School> list = new ArrayList<>(schools);
        String[] labels = list.stream().map(School::getName).toArray(String[]::new);
        int idx = ConsoleView.chooseFromList("Pick a school", labels);
        if (idx == 0) return;
        Researcher top = manager.getTopResearcher(list.get(idx - 1));
        if (top != null) ConsoleView.print("Top: " + ((User) top).getName()
                + " | h-index=" + top.getHIndex());
        else ConsoleView.print("(school has no researchers)");
    }

    private void topResearcherOverall() {
        Researcher top = manager.getTopResearcherOfYear();
        if (top != null) ConsoleView.print("Top researcher overall: "
                + ((User) top).getName() + " | h-index=" + top.getHIndex());
        else ConsoleView.print("(no researchers found)");
    }

    private void allUniversityPapers() {
        String[] opts = {"by citations (desc)", "by date (desc)"};
        int c = ConsoleView.chooseFromList("Sort", opts);
        if (c == 0) return;
        Comparator<ResearchPaper> cmp = c == 1
                ? PaperComparators.byCitations()
                : PaperComparators.byDate();
        Database.getInstance().printAllPapers(cmp);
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
