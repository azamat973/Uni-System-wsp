package main.service;

import main.model.user.User;

import java.util.*;
/**
 * Observer pattern — keeps a list of subscribed {@link User}s and broadcasts
 * a string to all of them whenever {@link #notifySubscribers(String)} is
 * called. Use case: a manager publishes news, every subscriber gets a
 * notification.
 */
public class NotificationService {
    private List<User> subscribers;

    public NotificationService() {
        subscribers = new ArrayList<>();
    }

    public void subscribe(User user) {
        if (!subscribers.contains(user)) {
            subscribers.add(user);
            System.out.println(user.getName() + " subscribed to notifications.");
        }
    }

    public void unsubscribe(User user) {
        subscribers.remove(user);
        System.out.println(user.getName() + " unsubscribed.");
    }

    public void notifySubscribers(String message) {
        System.out.println("Notification: " + message);
        for (User u : subscribers) System.out.println("  -> Sent to " + u.getName() + " " + u.getSurname());
    }

}
