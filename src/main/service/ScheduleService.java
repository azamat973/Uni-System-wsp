package main.service;
import main.model.course.*;
import main.enumm.LessonType;
import java.util.*;

/**
 * Bonus feature: room/lesson scheduling. Keeps a per-room list of lessons
 * and checks for room/time conflicts via {@link #isRoomAvailable(String, Date)}.
 */
public class ScheduleService {
    private Map<String, List<Lesson>> schedule = new HashMap<>();

    public void addLesson(Course course, Lesson lesson) {
        course.addLesson(lesson);
        String key = lesson.getRoom();
        schedule.computeIfAbsent(key, k -> new ArrayList<>()).add(lesson);
        System.out.println("Lesson added: " + course.getName() + " - " + lesson);
    }

    public List<Lesson> getLessonsByRoom(String roomNumber) {
        return schedule.getOrDefault(roomNumber, new ArrayList<>());
    }

    public boolean isRoomAvailable(String roomNumber, Date date) {
        List<Lesson> lessons = getLessonsByRoom(roomNumber);
        for (Lesson l : lessons) {
            if (l.getDate().equals(date)) return false;
        }
        return true;
    }

    public void printSchedule(Course course) {
        System.out.println("Schedule for " + course.getName() + ":");
        for (Lesson l : course.getLessons()) System.out.println("  " + l);
    }
}
