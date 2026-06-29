package main.model.user;

import main.enumm.TeacherTitle;
import main.model.course.Course;
import main.model.course.Mark;
import main.model.faculty.School;
import main.model.research.ResearchPaper;
import main.model.research.ResearchProject;
import main.model.research.Researcher;
import main.model.research.ResearcherProfile;
import java.util.*;

/**
 * Teaching staff member. Holds a {@link TeacherTitle}, a list of courses the
 * teacher is assigned to (course can have more than one instructor), a running
 * rating (running average of student ratings), and an optional research
 * profile.
 *
 * <p>If the title is {@link TeacherTitle#PROFESSOR}, a {@link ResearcherProfile}
 * is created eagerly in the constructor — professors are always researchers
 * per the course requirements. Lower-ranked teachers can still opt in via
 * {@link #initResearchProfile()}.
 */
public class Teacher extends Employee implements Researcher {
    private TeacherTitle title;
    private List<Course> courses;
    private double rating;
    private int ratingCount;
    private School school;
    private ResearcherProfile researchProfile;

    public Teacher() {
        courses = new ArrayList<>();
    }

    public Teacher(String id, String login, String password, String name, String surname, String department, double salary, TeacherTitle title, School school) {
        super(id, login, password, name, surname, department, salary);
        this.title = title; this.school = school;
        this.courses = new ArrayList<>(); this.rating = 0; this.ratingCount = 0;
        if (title == TeacherTitle.PROFESSOR) researchProfile = new ResearcherProfile();
    }

    public List<Course> viewCourses() {
        return courses;
    }

    public void manageCourse(Course course) {
        if (!courses.contains(course)) courses.add(course);
        System.out.println(getName() + " is managing course: " + course.getName());
    }

    public List<Student> viewStudents(Course course) {
        return course.getStudents();
    }

    public void putMark(Student student, Course course, Mark mark) {
        student.addMark(mark);
        System.out.println(getName() + " put mark for " + student.getName() + " in " + course.getName() + ": " + mark.getTotalMark());
    }

    public String generateMarkReport(Course course) {
        StringBuilder sb = new StringBuilder("=== Mark Report: " + course.getName() + " ===\n");
        for (Student s : course.getStudents()) {
            for (Mark m : s.getMarks()) {
                if (m.getCourse().equals(course))
                    sb.append(s.getName()).append(" ").append(s.getSurname()).append(": ").append(m.getTotalMark()).append(" (").append(m.getGrade()).append(")\n");
            }
        }
        return sb.toString();
    }

    public String getInfo() {
        return getName() + " " + getSurname() + " | " + title + " | Rating: " + String.format("%.1f", rating) + " | " + getDepartment();
    }

    public void addRating(int rate) {
        rating = (rating * ratingCount + rate) / (ratingCount + 1);
        ratingCount++;
    }

    public void initResearchProfile() {
        if (researchProfile == null) researchProfile = new ResearcherProfile();
    }

    @Override
    public List<ResearchPaper> getResearchPapers() {
        return researchProfile != null ? researchProfile.getAllPapers() : new ArrayList<>();
    }

    @Override
    public void printPapers(Comparator comparator) {
        if (researchProfile == null) { System.out.println("Not a researcher."); return; }
        List<ResearchPaper> papers = new ArrayList<>(researchProfile.getAllPapers());
        Collections.sort(papers, comparator);
        System.out.println("Papers by " + getName() + ":");
        for (ResearchPaper p : papers) System.out.println("  " + p);
    }

    @Override
    public int getHIndex() {
        return researchProfile != null ? researchProfile.calculateHIndex() : 0;
    }

    @Override
    public List<ResearchProject> getResearchProjects() {
        return researchProfile != null ? researchProfile.getProjects() : new ArrayList<>();
    }

    @Override
    public void addResearchPaper(ResearchPaper paper) {
        initResearchProfile(); researchProfile.addPaper(paper);
    }

    @Override
    public void joinProject(ResearchProject project) {
        initResearchProfile(); researchProfile.addProject(project);
    }

    @Override
    public School getSchool() {
        return school;
    }

    public TeacherTitle getTitle() {
        return title;
    }

    public void setTitle(TeacherTitle title) {
        this.title = title;
    }

    public double getRating() {
        return rating;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public void setSchool(School school) {
        this.school = school;
    }

}
