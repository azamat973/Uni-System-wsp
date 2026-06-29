package main.controller;

import main.View.ConsoleView;
import main.View.MenuView;
import main.enumm.ManagerType;
import main.enumm.TeacherTitle;
import main.model.common.Complaint;
import main.model.common.News;
import main.model.course.Course;
import main.model.faculty.School;
import main.model.research.ResearchPaper;
import main.model.user.Admin;
import main.model.user.Manager;
import main.model.user.Student;
import main.model.user.Teacher;
import main.model.user.User;
import main.repository.Database;
import main.service.UserService;
import main.util.SearchUtility;

import java.util.List;

/**
 * Interactive controller for an authenticated {@link Admin}.
 * The admin can create/remove/update users, inspect log files and complaints,
 * read all news and search across the system.
 */
public class AdminController {
    private final Admin admin;
    private final UserService userService = new UserService();

    public AdminController(Admin admin) { this.admin = admin; }

    public void run() {
        boolean running = true;
        while (running) {
            MenuView.showAdminMenu(admin.getName());
            int choice = ConsoleView.getIntInput("Choose");
            switch (choice) {
                case 1: addUser();        break;
                case 2: removeUser();     break;
                case 3: updateUser();     break;
                case 4: admin.viewLogFiles(); break;
                case 5: viewAllUsers();   break;
                case 6: viewComplaints(); break;
                case 7: viewAllNews();    break;
                case 8: search();         break;
                case 9: case 0:
                    admin.logout();
                    running = false;
                    break;
                default: ConsoleView.printError("Invalid option.");
            }
        }
    }

    // ---------------- Users ----------------

    private void addUser() {
        String[] roles = {"Student", "Teacher", "Manager", "Admin"};
        int role = ConsoleView.chooseFromList("User type", roles);
        if (role == 0) return;

        String id      = ConsoleView.getInput("ID");
        if (userService.findById(id) != null) {
            ConsoleView.printError("A user with this ID already exists.");
            return;
        }
        String login   = ConsoleView.getInput("Login");
        String pass    = ConsoleView.getInput("Password");
        String name    = ConsoleView.getInput("Name");
        String surname = ConsoleView.getInput("Surname");

        User user = null;
        switch (role) {
            case 1: { // Student
                int year = (int) ConsoleView.getDoubleInRange("Year of study", 1, 4);
                School sc = pickOrCreateSchool();
                user = new Student(id, login, pass, name, surname, year, sc);
                break;
            }
            case 2: { // Teacher
                String dep = ConsoleView.getInput("Department");
                double sal = ConsoleView.getDoubleInput("Salary");
                String[] titles = {"TUTOR", "LECTOR", "SENIOR_LECTOR", "PROFESSOR"};
                int ti = ConsoleView.chooseFromList("Title", titles);
                if (ti == 0) return;
                TeacherTitle title = TeacherTitle.valueOf(titles[ti - 1]);
                School sc = pickOrCreateSchool();
                Teacher t = new Teacher(id, login, pass, name, surname, dep, sal, title, sc);
                if (title == TeacherTitle.PROFESSOR) sc.addResearcher(t);
                user = t;
                break;
            }
            case 3: { // Manager
                String dep = ConsoleView.getInput("Department");
                double sal = ConsoleView.getDoubleInput("Salary");
                String[] types = {"OR", "DEPARTMENT"};
                int mi = ConsoleView.chooseFromList("Manager type", types);
                if (mi == 0) return;
                ManagerType type;
                try { type = ManagerType.valueOf(types[mi - 1]); }
                catch (IllegalArgumentException e) { type = ManagerType.OR; }
                user = new Manager(id, login, pass, name, surname, dep, sal, type);
                break;
            }
            case 4: { // Admin
                String dep = ConsoleView.getInput("Department");
                double sal = ConsoleView.getDoubleInput("Salary");
                user = new Admin(id, login, pass, name, surname, dep, sal);
                break;
            }
        }
        if (user != null) admin.addUser(user);
    }

    private School pickOrCreateSchool() {
        // For simplicity, just ask for the name and create a fresh School each time;
        // demos don't need a global registry.
        String name = ConsoleView.getInput("School name");
        return new School(name);
    }

    private void removeUser() {
        List<User> all = userService.getAllUsers();
        if (all.isEmpty()) { ConsoleView.print("No users."); return; }
        String[] labels = all.stream().map(User::toString).toArray(String[]::new);
        int idx = ConsoleView.chooseFromList("Pick a user to remove", labels);
        if (idx == 0) return;
        User u = all.get(idx - 1);
        if (u.equals(admin)) {
            ConsoleView.printError("Cannot remove yourself.");
            return;
        }
        if (ConsoleView.getYesNo("Really remove " + u + "?")) admin.removeUser(u);
    }

    private void updateUser() {
        List<User> all = userService.getAllUsers();
        if (all.isEmpty()) { ConsoleView.print("No users."); return; }
        String[] labels = all.stream().map(User::toString).toArray(String[]::new);
        int idx = ConsoleView.chooseFromList("Pick a user to update", labels);
        if (idx == 0) return;
        User u = all.get(idx - 1);

        String[] fields = {"Name", "Surname", "Login", "Password"};
        int fi = ConsoleView.chooseFromList("Field to update", fields);
        if (fi == 0) return;
        String newVal = ConsoleView.getInput("New value");
        switch (fi) {
            case 1: u.setName(newVal);     break;
            case 2: u.setSurname(newVal);  break;
            case 3: u.setLogin(newVal);    break;
            case 4: u.setPassword(newVal); break;
        }
        admin.updateUser(u);
    }

    private void viewAllUsers() {
        ConsoleView.printHeader("All Users (" + userService.getAllUsers().size() + ")");
        for (User u : userService.getAllUsers()) {
            String type = u.getClass().getSimpleName();
            ConsoleView.print("  [" + type + "] " + u);
        }
    }

    // ---------------- Complaints / news ----------------

    private void viewComplaints() {
        ConsoleView.printHeader("Complaints");
        List<Complaint> all = Database.getInstance().getComplaints();
        if (all.isEmpty()) { ConsoleView.print("(none filed)"); return; }
        for (Complaint c : all) ConsoleView.print("  " + c);
    }

    private void viewAllNews() {
        ConsoleView.printHeader("All News");
        List<News> news = Database.getInstance().getNews();
        if (news.isEmpty()) { ConsoleView.print("(none)"); return; }
        for (News n : news) ConsoleView.print("  • " + n.getTitle() + " — " + n.getContent());
    }

    // ---------------- Search ----------------

    private void search() {
        String[] opts = {"Search users by name", "Search courses by name", "Search papers by title"};
        int c = ConsoleView.chooseFromList("Search", opts);
        if (c == 0) return;
        String pattern = ConsoleView.getInput("Regex pattern");
        switch (c) {
            case 1:
                for (User u : SearchUtility.searchUsersByName(pattern))
                    ConsoleView.print("  " + u);
                break;
            case 2:
                for (Course co : SearchUtility.searchCoursesByName(pattern))
                    ConsoleView.print("  " + co);
                break;
            case 3:
                for (ResearchPaper p : SearchUtility.searchPapersByTitle(pattern))
                    ConsoleView.print("  " + p);
                break;
        }
    }
}
