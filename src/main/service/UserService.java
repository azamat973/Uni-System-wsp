package main.service;


import main.model.user.*;
import main.repository.Database;
import java.util.*;
import java.util.stream.Collectors;
/**
 * Service layer for user lifecycle and authentication. Wraps the singleton
 * {@link Database} so controllers never touch the persistence layer
 * directly.
 */
public class UserService {
    private Database db = Database.getInstance();

    public void addUser(User user) { db.addUser(user); }
    public void removeUser(User user) { db.removeUser(user); }
    public List<User> getAllUsers() { return db.getUsers(); }

    public User authenticate(String login, String password) {
        for (User u : db.getUsers()) {
            if (u.getLogin().equals(login) && u.getPassword().equals(password)) {
                u.login();
                return u;
            }
        }
        return null;
    }

    public List<Student> getAllStudents() {
        return db.getUsers().stream().filter(u -> u instanceof Student)
                .map(u -> (Student) u).collect(Collectors.toList());
    }
    public List<Teacher> getAllTeachers() {
        return db.getUsers().stream().filter(u -> u instanceof Teacher)
                .map(u -> (Teacher) u).collect(Collectors.toList());
    }
    public User findById(String id) {
        return db.getUsers().stream().filter(u -> u.getId().equals(id)).findFirst().orElse(null);
    }
}
