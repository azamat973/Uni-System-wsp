package main.model.user;

import java.io.Serializable;
import java.util.Objects;

/**
 * Root of the user hierarchy. Holds the fields every system actor needs —
 * id, login, password, name, surname and an authentication flag — and provides
 * the common {@link #login(String, String)} / {@link #logout()} behaviour.
 *
 * <p>{@code User} is declared {@code abstract} because it never makes sense to
 * instantiate a "generic user" — every real user is a {@link Student},
 * {@link Teacher}, {@link Manager} or {@link Admin}.
 *
 * <p>Equality is by {@code id} only, so the same user is recognised across
 * lists and sets regardless of any other state.
 */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private String login;
    private String password;
    private String name;
    private String surname;
    private boolean isLoggedIn;

    public User() {}
    public User(String id, String login, String password, String name, String surname) {
        this.id = id; this.login = login; this.password = password;
        this.name = name; this.surname = surname; this.isLoggedIn = false;
    }

    /**
     * Attempt to log this user in with the given credentials.
     * @return {@code true} on success, {@code false} on mismatch
     */
    public boolean login(String login, String password) {
        if (this.login.equals(login) && this.password.equals(password)) {
            this.isLoggedIn = true;
            System.out.println(name + " " + surname + " logged in successfully.");
            return true;
        }
        System.out.println("Invalid credentials for " + login);
        return false;
    }
    public boolean login() { this.isLoggedIn = true; return true; }
    public void logout() { this.isLoggedIn = false; System.out.println(name + " " + surname + " logged out."); }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }
    public boolean isLoggedIn() { return isLoggedIn; }

    @Override
    public String toString() { return name + " " + surname + " (ID: " + id + ")"; }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return Objects.equals(id, ((User) o).id);
    }
    @Override
    public int hashCode() { return Objects.hash(id); }
}
