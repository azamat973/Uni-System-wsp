package main.model.course;

import main.model.user.Student;
import main.enumm.Semester;
import java.io.Serializable;
import java.util.Date;

/**
 * Pending or approved registration request — links a student to a course
 * for a specific semester. The {@code approved} flag flips to {@code true}
 * only when a manager calls {@link #approve()} (typically via
 * {@code RegistrationService.approveEnrollment}).
 */
public class Enrollment implements Serializable {
    private Student student;
    private Course course;
    private Date enrollmentDate;
    private Semester semester;
    private boolean approved;

    public Enrollment() {}
    public Enrollment(Student student, Course course, Semester semester) {
        this.student = student; this.course = course;
        this.semester = semester; this.enrollmentDate = new Date(); this.approved = false;
    }

    public void approve() { this.approved = true; }
    public boolean isApproved() { return approved; }
    public Student getStudent() { return student; }
    public Course getCourse() { return course; }
    public Date getEnrollmentDate() { return enrollmentDate; }
    public Semester getSemester() { return semester; }

    @Override
    public String toString() {
        return student.getName() + " -> " + course.getName() + " (" + semester + ") " + (approved ? "[Approved]" : "[Pending]");
    }
}
