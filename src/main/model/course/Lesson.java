package main.model.course;

import main.enumm.LessonType;

import java.io.Serializable;
import java.util.Date;

/**
 * A single scheduled session of a course — either a lecture or a practice
 * (driven by {@link LessonType}), held in a specific room on a specific
 * date.
 */
public class Lesson implements Serializable {
    private LessonType type;
    private Date date;
    private String room;

    public Lesson() {}
    public Lesson(LessonType type, Date date, String room) {
        this.type = type; this.date = date; this.room = room;
    }

    public LessonType getType() {
        return type;
    }
    public Date getDate() {
        return date;
    }
    public String getRoom() {
        return room;
    }

    @Override
    public String toString() {
        return type + " | Room: " + room + " | " + date;
    }
}
