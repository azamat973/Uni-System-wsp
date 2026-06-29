package main.model.user;

import main.exception.CreditLimitException;
import main.exception.FailLimitException;
import main.exception.InvalidSupervisorException;
import main.model.course.Course;
import main.model.course.Mark;
import main.model.course.Transcript;
import main.model.faculty.School;
import main.model.research.ResearchPaper;
import main.model.research.ResearchProject;
import main.model.research.Researcher;
import main.model.research.ResearcherProfile;

import java.util.*;

/**
 * Bachelor-level student. Tracks the courses the student is enrolled in,
 * their marks, total earned credits, GPA (on the 4.0 scale, credit-weighted),
 * an optional supervisor, and — once {@link #initResearchProfile()} is called —
 * a {@link ResearcherProfile} that turns the student into a {@link Researcher}.
 *
 * <p>The {@code 21-credit} cap and the {@code h-index ≥ 3} supervisor rule for
 * 4th-year students are enforced here via {@link CreditLimitException} and
 * {@link InvalidSupervisorException}.
 *
 * <p>Implements {@link Comparable} by GPA descending, so any
 * {@code Collections.sort(...)} on a list of students produces a ranked roster.
 */
public class Student extends User implements Researcher, Comparable<Student> {
    private double gpa;
    private int yearOfStudy;
    private int totalCredits;
    private int failedCourses;
    private Researcher supervisor;
    private List<Course> courses;
    private List<Mark> marks;
    private School school;
    private ResearcherProfile researchProfile;

    public Student() { courses = new ArrayList<>(); marks = new ArrayList<>(); }
    public Student(String id, String login, String password, String name, String surname,
                   int yearOfStudy, School school) {
        super(id, login, password, name, surname);
        this.yearOfStudy = yearOfStudy; this.school = school;
        this.courses = new ArrayList<>(); this.marks = new ArrayList<>();
        this.totalCredits = 0; this.failedCourses = 0; this.gpa = 0.0;
    }

    public void registerForCourse(Course course) throws CreditLimitException {
        if (totalCredits + course.getCredits() > 21) {
            throw new CreditLimitException("Cannot register: total credits would exceed 21. Current: " + totalCredits + ", Course: " + course.getCredits());
        }
        courses.add(course);
        course.addStudent(this);
        totalCredits += course.getCredits();
        System.out.println(getName() + " registered for " + course.getName());
    }

    public List<Mark> viewMarks() {
        System.out.println("Marks for " + getName() + ":");
        for (Mark m : marks) System.out.println("  " + m);
        return marks;
    }

    public void addMark(Mark mark) {
        marks.add(mark);
        if (!mark.isPassed()) failedCourses++;
        recalculateGPA();
    }

    public void checkFailLimit() throws FailLimitException {
        if (failedCourses > 3) throw new FailLimitException("Student " + getName() + " has failed more than 3 courses!");
    }

    /**
     * Recompute GPA on the 4.0 scale as a credit-weighted average of grade points
     * over all marks. Empty mark list yields GPA = 0.0.
     */
    private void recalculateGPA() {
        if (marks.isEmpty()) { gpa = 0; return; }
        double weightedSum = 0;
        int totalCredits = 0;
        for (Mark m : marks) {
            int credits = m.getCourse().getCredits();
            weightedSum += m.getGradePoints() * credits;
            totalCredits += credits;
        }
        gpa = totalCredits > 0 ? weightedSum / totalCredits : 0;
    }

    public Transcript getTranscript() { return new Transcript(this, marks); }

    public void rateTeacher(Teacher teacher, int rate) {
        teacher.addRating(rate);
        System.out.println(getName() + " rated " + teacher.getName() + " with " + rate);
    }

    public void setSupervisor(Researcher researcher) throws InvalidSupervisorException {
        if (yearOfStudy == 4 && researcher.getHIndex() < 3) {
            throw new InvalidSupervisorException("Supervisor h-index is " + researcher.getHIndex() + ", must be >= 3");
        }
        this.supervisor = researcher;
        System.out.println(getName() + "'s supervisor set to " + ((User) researcher).getName());
    }

    @Override public int compareTo(Student other) { return Double.compare(other.gpa, this.gpa); }

    // Researcher interface delegation to ResearcherProfile
    public void initResearchProfile() {
        if (researchProfile == null) researchProfile = new ResearcherProfile();
    }
    @Override public List<ResearchPaper> getResearchPapers() {
        return researchProfile != null ? researchProfile.getAllPapers() : new ArrayList<>();
    }
    @Override public void printPapers(Comparator comparator) {
        if (researchProfile == null) { System.out.println("Not a researcher."); return; }
        List<ResearchPaper> papers = new ArrayList<>(researchProfile.getAllPapers());
        Collections.sort(papers, comparator);
        for (ResearchPaper p : papers) System.out.println(p);
    }
    @Override public int getHIndex() { return researchProfile != null ? researchProfile.calculateHIndex() : 0; }
    @Override public List<ResearchProject> getResearchProjects() {
        return researchProfile != null ? researchProfile.getProjects() : new ArrayList<>();
    }
    @Override public void addResearchPaper(ResearchPaper paper) {
        initResearchProfile(); researchProfile.addPaper(paper);
    }
    @Override public void joinProject(ResearchProject project) {
        initResearchProfile(); researchProfile.addProject(project);
    }
    @Override public School getSchool() { return school; }

    public double getGpa() { return gpa; }
    public int getYearOfStudy() { return yearOfStudy; }
    public int getTotalCredits() { return totalCredits; }
    public int getFailedCourses() { return failedCourses; }
    public List<Course> getCourses() { return courses; }
    public List<Mark> getMarks() { return marks; }
    public Researcher getSupervisor() { return supervisor; }
    public void setSchool(School school) { this.school = school; }
    public void setYearOfStudy(int y) { this.yearOfStudy = y; }

    @Override
    public String toString() { return super.toString() + " | Year: " + yearOfStudy + " | GPA: " + String.format("%.2f", gpa); }
}
