package main.service;

import main.model.course.*;
import main.model.user.*;
import main.repository.Database;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service layer for producing textual reports — academic performance across
 * all students, a per-course breakdown, a per-teacher summary, and a list of
 * students sorted by GPA.
 */
public class ReportService {
    public String generateAcademicReport() {
        StringBuilder sb = new StringBuilder("=== Academic Performance Report ===\n");
        for (User u : Database.getInstance().getUsers()) {
            if (u instanceof Student) {
                Student s = (Student) u;
                sb.append(String.format("  %s %s - GPA: %.2f | Credits: %d\n", s.getName(), s.getSurname(), s.getGpa(), s.getTotalCredits()));
            }
        }
        return sb.toString();
    }

    public String generateCourseReport(Course course) {
        StringBuilder sb = new StringBuilder("=== Course Report: " + course.getName() + " ===\n");
        sb.append("  Students enrolled: ").append(course.getStudents().size()).append("\n");
        sb.append("  Instructors: ").append(course.getInstructors().size()).append("\n");
        for (Student s : course.getStudents()) {
            for (Mark m : s.getMarks()) {
                if (m.getCourse().equals(course))
                    sb.append(String.format("  %s: %.1f (%s)\n", s.getName(), m.getTotalMark(), m.getGrade()));
            }
        }
        return sb.toString();
    }

    public String generateTeacherReport(Teacher teacher) {
        StringBuilder sb = new StringBuilder("=== Teacher Report: " + teacher.getName() + " ===\n");
        for (Course c : teacher.viewCourses()) {
            sb.append("  Course: ").append(c.getName()).append(" | Students: ").append(c.getStudents().size()).append("\n");
        }
        sb.append("  Rating: ").append(String.format("%.1f", teacher.getRating())).append("\n");
        return sb.toString();
    }

    public List<Student> getStudentsSortedByGpa() {
        List<Student> students = new ArrayList<>();
        for (User u : Database.getInstance().getUsers()) if (u instanceof Student) students.add((Student) u);
        Collections.sort(students);
        return students;
    }
}