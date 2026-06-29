package main.model.course;

import main.enumm.Semester;
import main.model.user.Student;
import main.model.user.Teacher;

import java.io.Serializable;
import java.util.*;

/**
 * Catalog course. Carries the basic descriptor (id, name, credits, major,
 * year of study, semester) plus three live collections — instructors,
 * students and lessons — that the rest of the system mutates as enrollments
 * and assignments happen.
 *
 * <p>A course can have more than one instructor by design, satisfying the
 * "≥1 instructor per course" requirement. Equality and hash code are by
 * {@code courseId} so a course is a stable identity in lists and sets even
 * after its instructor/student rosters change.
 */
public class Course implements Serializable {
    private String courseId;
    private String name;
    private int credits;
    private List<Teacher> instructors;
    private List<Student> students;
    private List<Lesson> lessons;
    private String major;
    private int yearOfStudy;
    private Semester semester;

    public Course() {
        instructors = new ArrayList<>(); students = new ArrayList<>(); lessons = new ArrayList<>();
    }

    public Course(String courseId, String name, int credits, String major, int yearOfStudy, Semester semester) {
        this.courseId = courseId; this.name = name; this.credits = credits;
        this.major = major; this.yearOfStudy = yearOfStudy; this.semester = semester;
        this.instructors = new ArrayList<>(); this.students = new ArrayList<>(); this.lessons = new ArrayList<>();
    }

    public void addStudent(Student student) {
        if (!students.contains(student)) students.add(student);
    }
    public void addInstructor(Teacher teacher) {
        if (!instructors.contains(teacher)) instructors.add(teacher);
    }
    public void addLesson(Lesson lesson) {
        lessons.add(lesson);
    }

    public String getCourseId() {
        return courseId;
    }
    public String getName() {
        return name;
    }
    public int getCredits() {
        return credits;
    }
    public List<Teacher> getInstructors() {
        return instructors;
    }
    public List<Student> getStudents() {
        return students;
    }
    public List<Lesson> getLessons() {
        return lessons;
    }
    public String getMajor() {
        return major;
    }
    public int getYearOfStudy() {
        return yearOfStudy;
    }
    public Semester getSemester() {
        return semester;
    }

    @Override
    public String toString() {
        return courseId + " - " + name + " (" + credits + " credits, " + semester + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        return Objects.equals(courseId, ((Course) o).courseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseId);
    }
}
