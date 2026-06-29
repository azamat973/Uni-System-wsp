package main.model.course;

import main.model.user.Student;

import java.io.Serializable;

/**
 * Mark — assessment record for a student in a course.
 * Stores three components (first attestation 0-30, second attestation 0-30,
 * final exam 0-40) on a 100-point scale, and converts to a KBTU-style
 * letter grade plus a 4.0 GPA value via {@link #getGradePoints()}.
 */
public class Mark implements Serializable {
    private static final long serialVersionUID = 1L;

    private double firstAttestation;
    private double secondAttestation;
    private double finalExam;
    private Course course;
    private Student student;

    public Mark() {}

    public Mark(double firstAttestation, double secondAttestation, double finalExam, Course course, Student student) {
        this.firstAttestation = firstAttestation;
        this.secondAttestation = secondAttestation;
        this.finalExam = finalExam;
        this.course = course;
        this.student = student;
    }

    /** Total numeric score out of 100. */
    public double getTotalMark() {
        return firstAttestation + secondAttestation + finalExam;
    }

    /** Letter grade on the extended KBTU scale. */
    public String getGrade() {
        double total = getTotalMark();
        if (total >= 95) return "A";
        if (total >= 90) return "A-";
        if (total >= 85) return "B+";
        if (total >= 80) return "B";
        if (total >= 75) return "B-";
        if (total >= 70) return "C+";
        if (total >= 65) return "C";
        if (total >= 60) return "C-";
        if (total >= 55) return "D+";
        if (total >= 50) return "D";
        return "F";
    }

    /** GPA points on the 4.0 scale corresponding to the letter grade. */
    public double getGradePoints() {
        switch (getGrade()) {
            case "A":  return 4.00;
            case "A-": return 3.67;
            case "B+": return 3.33;
            case "B":  return 3.00;
            case "B-": return 2.67;
            case "C+": return 2.33;
            case "C":  return 2.00;
            case "C-": return 1.67;
            case "D+": return 1.33;
            case "D":  return 1.00;
            default:   return 0.00; // F
        }
    }

    /** KBTU pass threshold is total ≥ 50. */
    public boolean isPassed() {
        return getTotalMark() >= 50.0;
    }

    public double getFirstAttestation()  { return firstAttestation;  }
    public double getSecondAttestation() { return secondAttestation; }
    public double getFinalExam()         { return finalExam;         }
    public Course getCourse()            { return course;            }
    public Student getStudent()          { return student;           }

    @Override
    public String toString() {
        return course.getName()
                + ": ATT1=" + firstAttestation
                + " ATT2=" + secondAttestation
                + " Final=" + finalExam
                + " Total=" + getTotalMark()
                + " (" + getGrade() + ", " + String.format("%.2f", getGradePoints()) + ")";
    }
}

