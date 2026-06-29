package main.repository;
import main.model.user.User;

import java.io.Serializable;
import java.util.Date;

/**
 * Audit-log entry. Records that a particular user performed a particular
 * action at a particular timestamp. Currently written by {@link main.model.user.Admin}
 * on user CRUD operations.
 */
public class LogFile implements Serializable {
    private User user;
    private String action;
    private Date timestamp;

    public LogFile() {}
    public LogFile(User user, String action) {
        this.user = user; this.action = action; this.timestamp = new Date();
    }

    public User getUser() {
        return user;
    }
    public String getAction() {
        return action;
    }
    public Date getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + user.getName() + ": " + action;
    }
}
