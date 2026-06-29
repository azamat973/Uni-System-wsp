package main.model.common;
import main.model.user.Manager;

import java.io.Serializable;
import java.util.Date;

/**
 * A news announcement published by a {@link Manager}. Stored centrally in
 * the {@code Database}'s news list so every authenticated user (and the
 * public landing page) can list it.
 */
public class News implements Serializable {
    private String title;
    private String content;
    private Date date;
    private Manager author;

    public News() {}
    public News(String title, String content, Manager author) {
        this.title = title; this.content = content; this.author = author; this.date = new Date();
    }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public Date getDate() { return date; }
    public Manager getAuthor() { return author; }
    @Override public String toString() { return "[" + date + "] " + title + " - by " + author.getName(); }
}
