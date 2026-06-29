package main.model.research;

import java.io.Serializable;
import java.util.*;

/**
 * A published research paper. Fields are drawn from the canonical IEEE
 * metadata set: title, authors, journal, page count, publication date,
 * citation count and DOI. Equality is on DOI (the universally unique
 * identifier in academic literature).
 *
 * <p>Implements {@link Comparable} by date so calling {@code Collections.sort}
 * yields a chronological order by default; for citation/page-count rankings,
 * pass an explicit {@link main.util.PaperComparators} strategy.
 */
public class ResearchPaper implements Serializable, Comparable<ResearchPaper> {
    private String title;
    private List<String> authors;
    private String journal;
    private int pages;
    private Date datePublished;
    private int citations;
    private String doi;

    public ResearchPaper() {
        authors = new ArrayList<>();
    }

    public ResearchPaper(String title, List<String> authors, String journal, int pages, Date datePublished, int citations, String doi) {
        this.title = title; this.authors = authors; this.journal = journal;
        this.pages = pages; this.datePublished = datePublished; this.citations = citations; this.doi = doi;
    }

    public int getCitations() {
        return citations;
    }

    public void setCitations(int citations) {
        this.citations = citations;
    }

    public String getTitle() {
        return title;
    }

    public List<String> getAuthors() {
        return authors;
    }

    public String getJournal() {
        return journal;
    }

    public int getPages() {
        return pages;
    }

    public Date getDatePublished() {
        return datePublished;
    }

    public String getDoi() {
        return doi;
    }

    @Override
    public int compareTo(ResearchPaper other) {
        return this.datePublished.compareTo(other.datePublished);
    }

    @Override
    public String toString() {
        return "\"" + title + "\" | " + journal + " | Pages: " + pages + " | Citations: " + citations + " | " + datePublished;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ResearchPaper)) return false;
        return Objects.equals(doi, ((ResearchPaper) o).doi);
    }

    @Override
    public int hashCode() {
        return Objects.hash(doi);
    }

}
