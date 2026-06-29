package main.model.common;
import main.enumm.UrgencyLevel;
import main.model.user.Employee;

import java.io.Serializable;
import java.util.Date;

/**
 * A formal complaint filed by an {@link Employee}. Carries a free-text
 * description and an {@link UrgencyLevel}. Centrally stored in the
 * {@code Database} so the {@link main.model.user.Admin} can audit them.
 */
public class Complaint implements Serializable {
    private Employee sender;
    private UrgencyLevel urgencyLevel;
    private String description;
    private Date date;


    public Complaint(Employee sender, UrgencyLevel urgencyLevel, String description) {
        this.sender = sender; this.urgencyLevel = urgencyLevel; this.description = description; this.date = new Date();
    }

    public Employee getSender() {
        return sender;
    }

    public UrgencyLevel getUrgencyLevel() {
        return urgencyLevel;
    }

    public String getDescription() {
        return description;
    }

    public Date getDate() {
        return date;
    }

    @Override
    public String toString() {
        return "[" + urgencyLevel + "] " + sender.getName() + ": " + description;
    }
}