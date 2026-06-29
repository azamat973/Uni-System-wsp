package main.service;


import main.model.course.*;
import main.model.user.Student;
import java.util.*;

/**
 * Bonus feature: per-course, per-student attendance log. Stored as a nested
 * map ({@code courseId → studentId → list of dates}). Exposes a textual
 * attendance report for a whole course.
 */
public class AttendanceService {
    private Map<String, Map<String, List<Date>>> attendance = new HashMap<>();

    public void markAttendance(Course course, Student student, Date date) {
        String courseKey = course.getCourseId();
        String studentKey = student.getId();
        attendance.computeIfAbsent(courseKey, k -> new HashMap<>())
                .computeIfAbsent(studentKey, k -> new ArrayList<>()).add(date);
        System.out.println(student.getName() + " attended " + course.getName() + " on " + date);
    }

    public int getAttendanceCount(Course course, Student student) {
        String courseKey = course.getCourseId();
        String studentKey = student.getId();
        Map<String, List<Date>> courseAtt = attendance.get(courseKey);
        if (courseAtt == null) return 0;
        List<Date> dates = courseAtt.get(studentKey);
        return dates != null ? dates.size() : 0;
    }

    public double getAttendanceRate(Course course, Student student) {
        int attended = getAttendanceCount(course, student);
        int total = course.getLessons().size();
        return total > 0 ? (double) attended / total * 100 : 0;
    }

    public String getAttendanceReport(Course course) {
        StringBuilder sb = new StringBuilder("=== Attendance: " + course.getName() + " ===\n");
        for (Student s : course.getStudents()) {
            sb.append(String.format("  %s: %d lessons (%.0f%%)\n", s.getName(), getAttendanceCount(course, s), getAttendanceRate(course, s)));
        }
        return sb.toString();
    }
}
