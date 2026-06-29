package main.controller;

import main.View.ConsoleView;
import main.View.MenuView;
import main.model.common.News;
import main.model.user.Admin;
import main.model.user.Manager;
import main.model.user.Student;
import main.model.user.Teacher;
import main.model.user.User;
import main.repository.Database;
import main.service.UserService;
import main.util.DataSeeder;

/**
 * Entry-point controller. Seeds demo data on first run, displays the public
 * landing menu (Login / View news) and dispatches authenticated users to the
 * role-specific controller.
 */
public class MainController {
    private final UserService userService = new UserService();

    public void start() {
        ConsoleView.printHeader("University Information System");
        DataSeeder.seed();
        ConsoleView.print("Demo accounts: admin/admin123, manager/mgr123, "
                + "shamoi/prof123, abildayeva/teach123, "
                + "azamat/pass123, ilyas/pass123, bekzhan/pass123");

        boolean running = true;
        while (running) {
            MenuView.showMainMenu();
            int choice = ConsoleView.getIntInput("Choose");
            switch (choice) {
                case 1: login(); break;
                case 2: showPublicNews(); break;
                case 0:
                    running = false;
                    ConsoleView.print("Goodbye!");
                    break;
                default: ConsoleView.printError("Invalid option.");
            }
        }
    }

    private void login() {
        String login    = ConsoleView.getInput("Login");
        String password = ConsoleView.getInput("Password");
        User user = userService.authenticate(login, password);
        if (user == null) {
            ConsoleView.printError("Invalid credentials.");
            return;
        }
        ConsoleView.printSuccess("Welcome, " + user.getName() + "!");
        if      (user instanceof Student) new StudentController((Student) user).run();
        else if (user instanceof Admin)   new AdminController((Admin) user).run();
        else if (user instanceof Manager) new ManagerController((Manager) user).run();
        else if (user instanceof Teacher) new TeacherController((Teacher) user).run();
        else ConsoleView.printError("Unknown user type.");
    }

    private void showPublicNews() {
        ConsoleView.printHeader("Public News");
        var news = Database.getInstance().getNews();
        if (news.isEmpty()) {
            ConsoleView.print("(no news yet)");
        } else {
            for (News n : news) {
                ConsoleView.print(" • " + n.getTitle());
                ConsoleView.print("   " + n.getContent());
                ConsoleView.print("   — by " + n.getAuthor().getName() + " on " + n.getDate());
                ConsoleView.print("");
            }
        }
    }
}
