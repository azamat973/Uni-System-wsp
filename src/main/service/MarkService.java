package main.service;

import main.model.course.*;
import main.model.user.*;
import main.exception.FailLimitException;
import java.util.*;
/**
 * Service layer for posting marks and computing per-course averages.
 * Encapsulates the construction of {@link Mark} objects so controllers only
 * supply the three numeric components.
 */
public class MarkService {
    public void putMark(Teacher teacher, Student student, Course course, double att1, double att2, double fin) {
        Mark mark = new Mark(att1, att2, fin, course, student);
        student.addMark(mark);
        System.out.println(teacher.getName() + " put mark for " + student.getName() + " in " + course.getName() + ": " + mark.getTotalMark() + " (" + mark.getGrade() + ")");
    }

    public void checkStudentFails(Student student) throws FailLimitException {
        student.checkFailLimit();
    }

    public double getAverageForCourse(Course course) {
        List<Student> students = course.getStudents();
        if (students.isEmpty()) return 0;
        double sum = 0; int count = 0;
        for (Student s : students) {
            for (Mark m : s.getMarks()) {
                if (m.getCourse().equals(course)) { sum += m.getTotalMark(); count++; }
            }
        }
        return count > 0 ? sum / count : 0;
    }

    public Transcript generateTranscript(Student student) { return student.getTranscript(); }
}
