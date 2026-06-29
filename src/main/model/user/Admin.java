package main.model.user;
import main.repository.Database;
import main.repository.LogFile;
import java.util.*;

/**
 * System administrator. Has the privileged ability to create, remove and
 * update users; every such action is recorded as a {@link LogFile} entry,
 * giving the admin (and only the admin) an audit trail.
 */
public class Admin extends Employee {
    private List<LogFile> logFiles;

    public Admin() { logFiles = new ArrayList<>(); }
    public Admin(String id, String login, String password, String name, String surname,
                 String department, double salary) {
        super(id, login, password, name, surname, department, salary);
        this.logFiles = new ArrayList<>();
    }

    public void addUser(User user) {
        Database.getInstance().addUser(user);
        logFiles.add(new LogFile(this, "Added user: " + user));
        System.out.println("Admin " + getName() + " added user: " + user);
    }

    public void removeUser(User user) {
        Database.getInstance().removeUser(user);
        logFiles.add(new LogFile(this, "Removed user: " + user));
        System.out.println("Admin " + getName() + " removed user: " + user);
    }

    public void updateUser(User user) {
        logFiles.add(new LogFile(this, "Updated user: " + user));
        System.out.println("Admin " + getName() + " updated user: " + user);
    }

    public List<LogFile> viewLogFiles() {
        System.out.println("=== Log Files ===");
        for (LogFile lf : logFiles) System.out.println("  " + lf);
        return logFiles;
    }
}


