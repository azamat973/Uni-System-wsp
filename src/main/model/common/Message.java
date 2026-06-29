package main.model.common;
import main.model.user.Employee;

import java.io.Serializable;
import java.util.Date;

/**
 * An employee-to-employee direct message. Stored in the recipient's inbox
 * on {@link Employee#receiveMessage(Message)}.
 */
public class Message implements Serializable {
    private Employee sender;
    private Employee receiver;
    private String content;
    private Date date;

    public Message() {}
    public Message(Employee sender, Employee receiver, String content) {
        this.sender = sender; this.receiver = receiver; this.content = content; this.date = new Date();
    }

    public Employee getSender() {
        return sender;
    }

    public Employee getReceiver() {
        return receiver;
    }

    public String getContent() {
        return content;
    }

    public Date getDate() {
        return date;
    }

    @Override
    public String toString() {
        return "[" + date + "] " + sender.getName() + " -> " + receiver.getName() + ": " + content;
    }

}
