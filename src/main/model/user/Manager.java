package main.model.user;

import main.enumm.ManagerType;
import main.exception.CreditLimitException;
import main.model.common.News;
import main.model.common.Request;
import main.model.course.Course;
import main.model.faculty.School;
import main.model.research.ResearchPaper;
import main.model.research.Researcher;
import main.repository.Database;

import java.util.*;

/**
 * Administrative staff who approves enrollments, creates and assigns courses,
 * publishes news, and signs/receives requests. Distinguished from
 * {@link Admin} by responsibility scope — managers handle academic processes,
 * admins handle user accounts and audit.
 *
 * <p>The {@link ManagerType} enum captures the kind of office a manager works
 * for (OR = Office of Registrar, DEPARTMENT = departmental coordinator).
 */
public class Manager extends Employee {
    private ManagerType managerType;
    private List<News> newsList;
    private List<Request> requests;

    public Manager() {
        newsList = new ArrayList<>(); requests = new ArrayList<>();
    }

    public Manager(String id, String login, String password, String name, String surname, String department, double salary, ManagerType managerType) {
        super(id, login, password, name, surname, department, salary);
        this.managerType = managerType; this.newsList = new ArrayList<>(); this.requests = new ArrayList<>();
    }

    public void approveRegistration(Student student, Course course) throws CreditLimitException {
        student.registerForCourse(course);
        System.out.println("Manager " + getName() + " approved registration of " + student.getName() + " for " + course.getName());
    }

    public void addCourse(Course course) {
        Database.getInstance().addCourse(course);
        System.out.println("Manager " + getName() + " added course: " + course.getName());
    }

    public void assignCourse(Teacher teacher, Course course) {
        course.addInstructor(teacher);
        teacher.manageCourse(course);
        System.out.println("Manager " + getName() + " assigned " + teacher.getName() + " to " + course.getName());
    }

    public String createReport() {
        StringBuilder sb = new StringBuilder("=== Academic Performance Report ===\n");
        for (User u : Database.getInstance().getUsers()) {
            if (u instanceof Student) {
                Student s = (Student) u;
                sb.append(s.getName()).append(" ").append(s.getSurname()).append(" - GPA: ").append(String.format("%.2f", s.getGpa())).append("\n");
            }
        }
        return sb.toString();
    }

    public void manageNews(News news) {
        newsList.add(news);
        Database.getInstance().addNews(news);
        System.out.println("News published: " + news.getTitle());
    }

    public List<Student> viewStudentsSorted(Comparator<Student> comparator) {
        List<Student> students = new ArrayList<>();
        for (User u : Database.getInstance().getUsers()) if (u instanceof Student) students.add((Student) u);
        Collections.sort(students, comparator);
        return students;
    }

    public List<Teacher> viewTeachersSorted(Comparator<Teacher> comparator) {
        List<Teacher> teachers = new ArrayList<>();
        for (User u : Database.getInstance().getUsers()) if (u instanceof Teacher) teachers.add((Teacher) u);
        Collections.sort(teachers, comparator);
        return teachers;
    }

    public List<Request> viewRequests() {
        return requests;
    }

    public void addRequest(Request r) {
        requests.add(r);
        Database.getInstance().addRequest(r);
    }

    public Researcher getTopResearcher(School school) {
        Researcher top = null; int maxCitations = 0;
        for (Researcher r : school.getResearchers()) {
            int total = 0;
            for (ResearchPaper p : r.getResearchPapers()) total += p.getCitations();
            if (total > maxCitations) { maxCitations = total; top = r; }
        }
        return top;
    }

    public Researcher getTopResearcherOfYear() {
        Researcher top = null; int maxCitations = 0;
        for (Researcher r : Database.getInstance().getAllResearchers()) {
            int total = 0;
            for (ResearchPaper p : r.getResearchPapers()) total += p.getCitations();
            if (total > maxCitations) { maxCitations = total; top = r; }
        }
        return top;
    }

    public ManagerType getManagerType() {
        return managerType;
    }
}
