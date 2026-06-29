package main.service;

import main.model.course.*;
import main.model.user.*;
import main.repository.Database;
import java.util.*;

/**
 * Service layer for course catalogue queries and teacher-to-course
 * assignments. All persistence goes through the singleton {@link Database}.
 */
public class CourseService {
    private Database db = Database.getInstance();

    public void addCourse(Course course) { db.addCourse(course); }
    public List<Course> getAllCourses() { return db.getCourses(); }

    public void assignTeacher(Teacher teacher, Course course) {
        course.addInstructor(teacher);
        teacher.manageCourse(course);
    }
    public List<Course> getCoursesByTeacher(Teacher teacher) { return teacher.viewCourses(); }
    public List<Student> getStudentsInCourse(Course course) { return course.getStudents(); }

    public Course findById(String courseId) {
        return db.getCourses().stream().filter(c -> c.getCourseId().equals(courseId)).findFirst().orElse(null);
    }
}