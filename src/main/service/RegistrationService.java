package main.service;

import main.model.course.*;
import main.model.user.Student;
import main.exception.CreditLimitException;
import main.enumm.Semester;
import java.util.*;

/**
 * Service layer for the two-step enrollment workflow: students file an
 * {@link Enrollment} request via {@link #requestEnrollment(Student, Course, Semester)},
 * and a manager later approves or rejects it.
 *
 * <p>Lives as a single shared instance inside {@link main.repository.Database}
 * so a request created by a student is visible to the manager who approves
 * it — every controller obtains this service via
 * {@code Database.getInstance().getRegistrationService()}.
 */
public class RegistrationService {
    private List<Enrollment> enrollments = new ArrayList<>();

    public Enrollment requestEnrollment(Student student, Course course, Semester semester) {
        Enrollment e = new Enrollment(student, course, semester);
        enrollments.add(e);
        System.out.println("Enrollment request: " + e);
        return e;
    }

    public void approveEnrollment(Enrollment enrollment) throws CreditLimitException {
        Student s = enrollment.getStudent();
        Course c = enrollment.getCourse();
        s.registerForCourse(c);
        enrollment.approve();
        System.out.println("Approved: " + enrollment);
    }

    public List<Enrollment> getPendingEnrollments() {
        List<Enrollment> pending = new ArrayList<>();
        for (Enrollment e : enrollments) if (!e.isApproved()) pending.add(e);
        return pending;
    }
    public List<Enrollment> getAllEnrollments() { return enrollments; }
}
