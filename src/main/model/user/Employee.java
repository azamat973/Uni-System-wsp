package main.model.user;

import main.model.common.Complaint;
import main.model.common.Message;
import main.enumm.UrgencyLevel;

import java.util.*;

/**
 * Salaried staff member — common superclass for {@link Teacher},
 * {@link Manager} and {@link Admin}. Adds department, salary, hire date and
 * an inbox to the basic {@link User} fields, and exposes the universal
 * employee actions {@link #sendMessage(Employee, String)} and
 * {@link #sendComplaint(String)}.
 */
public class Employee extends User {
    private String department;
    private double salary;
    private Date hireDate;
    private List<Message> inbox;

    public Employee() {
        this.inbox = new ArrayList<>();
    }

    public Employee(String id, String login, String password, String name, String surname, String department, double salary) {
        super(id, login, password, name, surname);
        this.department = department; this.salary = salary;
        this.hireDate = new Date(); this.inbox = new ArrayList<>();
    }

    public void sendMessage(Employee receiver, String content) {
        Message msg = new Message(this, receiver, content);
        receiver.receiveMessage(msg);
        System.out.println(getName() + " sent message to " + receiver.getName() + ": " + content);
    }

    public void receiveMessage(Message msg) {
        inbox.add(msg);
    }

    public void sendComplaint(String description) {
        Complaint c = new Complaint(this, UrgencyLevel.MEDIUM, description);
        main.repository.Database.getInstance().addComplaint(c);
        System.out.println(getName() + " filed complaint: " + description);
    }

    public void sendComplaint(String description, UrgencyLevel level) {
        Complaint c = new Complaint(this, level, description);
        main.repository.Database.getInstance().addComplaint(c);
        System.out.println(getName() + " filed " + level + " complaint: " + description);
    }

    public String getDepartment() {
        return department;
    }
    public void setDepartment(String department) {
        this.department = department;
    }
    public double getSalary() {
        return salary;
    }
    public void setSalary(double salary) {
        this.salary = salary;
    }
    public Date getHireDate() {
        return hireDate;
    }
    public void setHireDate(Date hireDate) {
        this.hireDate = hireDate;
    }
    public List<Message> getInbox() {
        return inbox;
    }

    @Override
    public boolean equals(Object o) {
        if (!super.equals(o)) return false;
        Employee e = (Employee) o;
        return Objects.equals(department, e.department);
    }
    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), department);
    }

    @Override
    public String toString() {
        return super.toString() + " [" + department + "]";
    }
}
