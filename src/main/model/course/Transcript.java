package main.model.course;

import main.model.user.Student;

import java.io.Serializable;
import java.util.*;

/**
 * A read-only academic transcript snapshot: the list of marks a student has
 * received and the credit-weighted GPA computed from them on the 4.0 scale.
 * Generated fresh on demand via {@link Student#getTranscript()} so it always
 * reflects the latest state.
 */
public class Transcript implements Serializable {
    private Student student;
    private List<Mark> marks;
    private double gpa;

    public Transcript() {
        marks = new ArrayList<>();
    }

    public Transcript(Student student, List<Mark> marks) {
        this.student = student; this.marks = new ArrayList<>(marks); calculateGPA();
    }

    /** Credit-weighted GPA on the 4.0 scale across all marks in the transcript. */
    public double calculateGPA() {
        if (marks.isEmpty()) { gpa = 0; return 0; }
        double weightedSum = 0;
        int totalCredits = 0;
        for (Mark m : marks) {
            int credits = m.getCourse().getCredits();
            weightedSum += m.getGradePoints() * credits;
            totalCredits += credits;
        }
        gpa = totalCredits > 0 ? weightedSum / totalCredits : 0;
        return gpa;
    }

    /** Sum of credits earned (only courses the student has passed). */
    public int getTotalCredits() {
        int total = 0;
        for (Mark m : marks) if (m.isPassed()) total += m.getCourse().getCredits();
        return total;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("=== Transcript: " + student.getName() + " " + student.getSurname() + " ===\n");
        for (Mark m : marks) sb.append("  ").append(m).append("\n");
        sb.append("GPA: ").append(String.format("%.2f", gpa)).append(" | Credits: ").append(getTotalCredits());
        return sb.toString();
    }
}
