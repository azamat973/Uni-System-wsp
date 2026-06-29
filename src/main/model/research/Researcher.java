package main.model.research;

import main.model.faculty.School;

import java.util.*;

/**
 * The {@code Researcher} capability — a horizontal role implemented by any
 * actor in the system that publishes papers and joins projects.
 *
 * <p>Modeled as an <b>interface</b>, not an abstract class, on purpose:
 * researcher-ness cuts across the user hierarchy. A {@link main.model.user.Teacher}
 * is a researcher iff their title is PROFESSOR (or they opted in); a
 * {@link main.model.user.Student} is a researcher iff they have initialised a
 * research profile. Using an interface lets the same trait sit on otherwise
 * unrelated branches of the {@code User} hierarchy without forcing a common
 * abstract superclass and without multiple inheritance.
 *
 * <p>Implementations typically delegate to a {@link ResearcherProfile} so the
 * h-index, paper list and project list are all in one place and easy to
 * (de)serialise.
 */
public interface Researcher {
    /** Papers authored or co-authored by this researcher, unsorted. */
    List<ResearchPaper> getResearchPapers();

    /**
     * Print all papers, sorted by the given {@link Comparator}.
     * Pass {@link main.util.PaperComparators#byCitations()} or
     * {@link main.util.PaperComparators#byDate()} as the strategy.
     */
    void printPapers(Comparator<ResearchPaper> comparator);

    /** Current h-index, computed from this researcher's paper citation counts. */
    int getHIndex();

    /** Projects this researcher participates in. */
    List<ResearchProject> getResearchProjects();

    /** Register a new paper for this researcher. */
    void addResearchPaper(ResearchPaper paper);

    /** Join a project. */
    void joinProject(ResearchProject project);

    /** The school this researcher is affiliated with. */
    School getSchool();
}
