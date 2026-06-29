package main.repository;

import main.model.common.Complaint;
import main.model.common.News;
import main.model.common.Request;
import main.model.course.Course;
import main.model.research.ResearchPaper;
import main.model.research.Researcher;
import main.model.user.User;
import main.service.RegistrationService;

import java.io.*;
import java.util.*;

/**
 * Singleton in-memory store for all entities in the system.
 * Holds users, courses, plus a single shared {@link RegistrationService}
 * so that pending enrollments created by students are visible to managers.
 * Also keeps News, Complaints and Requests centrally.
 */
public class Database implements Serializable {
    private static final long serialVersionUID = 1L;

    private static Database instance;

    private List<User> users;
    private List<Course> courses;
    private List<News> newsList;
    private List<Complaint> complaints;
    private List<Request> requests;
    private RegistrationService registrationService;

    private Database() {
        users               = new ArrayList<>();
        courses             = new ArrayList<>();
        newsList            = new ArrayList<>();
        complaints          = new ArrayList<>();
        requests            = new ArrayList<>();
        registrationService = new RegistrationService();
    }

    public static Database getInstance() {
        if (instance == null) instance = new Database();
        return instance;
    }

    // ---------- Users ----------
    public void       addUser(User user)    { users.add(user); }
    public void       removeUser(User user) { users.remove(user); }
    public List<User> getUsers()            { return users; }

    // ---------- Courses ----------
    public void         addCourse(Course course) { courses.add(course); }
    public List<Course> getCourses()             { return courses; }

    // ---------- News ----------
    public void       addNews(News news) { newsList.add(news); }
    public List<News> getNews()          { return newsList; }

    // ---------- Complaints ----------
    public void            addComplaint(Complaint c) { complaints.add(c); }
    public List<Complaint> getComplaints()           { return complaints; }

    // ---------- Requests ----------
    public void          addRequest(Request r) { requests.add(r); }
    public List<Request> getRequests()         { return requests; }

    // ---------- Registration service (shared) ----------
    public RegistrationService getRegistrationService() { return registrationService; }

    // ---------- Researchers ----------
    public List<Researcher> getAllResearchers() {
        List<Researcher> res = new ArrayList<>();
        for (User u : users) if (u instanceof Researcher) res.add((Researcher) u);
        return res;
    }

    public void printAllPapers(Comparator<ResearchPaper> comparator) {
        List<ResearchPaper> all = new ArrayList<>();
        for (Researcher r : getAllResearchers()) all.addAll(r.getResearchPapers());
        Collections.sort(all, comparator);
        System.out.println("=== All University Papers ===");
        for (ResearchPaper p : all) System.out.println("  " + p);
    }

    // ---------- Persistence ----------
    public void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("university.dat"))) {
            oos.writeObject(users);
            oos.writeObject(courses);
            System.out.println("Data saved successfully.");
        } catch (IOException e) { System.out.println("Save error: " + e.getMessage()); }
    }

    @SuppressWarnings("unchecked")
    public void load() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("university.dat"))) {
            users   = (List<User>) ois.readObject();
            courses = (List<Course>) ois.readObject();
            System.out.println("Data loaded successfully.");
        } catch (Exception e) { System.out.println("Load error: " + e.getMessage()); }
    }
}
