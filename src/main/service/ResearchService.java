package main.service;
import main.model.research.*;
import main.model.user.*;
import main.model.faculty.School;
import main.exception.*;
import main.repository.Database;
import java.util.*;

/**
 * Service layer for everything research-related: adding papers to a
 * researcher's profile, creating projects, sorting papers via a passed-in
 * {@link Comparator} (Strategy), and looking up the top researcher of a
 * school or of the whole university.
 */
public class ResearchService {
    public void addPaper(Researcher researcher, ResearchPaper paper) {
        researcher.addResearchPaper(paper);
        System.out.println("Paper added: " + paper.getTitle());
    }

    public void createProject(ResearchProject project) {
        System.out.println("Research project created: " + project.getTopic());
    }

    public void addParticipant(ResearchProject project, Researcher researcher) throws NotResearcherException {
        project.addParticipant(researcher);
    }

    public void printPapersSorted(Researcher researcher, Comparator<ResearchPaper> comparator) {
        researcher.printPapers(comparator);
    }

    public void printAllUniversityPapers(Comparator<ResearchPaper> comparator) {
        Database.getInstance().printAllPapers(comparator);
    }

    public Researcher getTopResearcher(School school) { return school.getTopResearcher(); }

    public Researcher getTopResearcherOverall() {
        Researcher top = null; int max = 0;
        for (Researcher r : Database.getInstance().getAllResearchers()) {
            int total = 0;
            for (ResearchPaper p : r.getResearchPapers()) total += p.getCitations();
            if (total > max) { max = total; top = r; }
        }
        return top;
    }

    public void setSupervisor(Student student, Researcher supervisor) throws InvalidSupervisorException {
        student.setSupervisor(supervisor);
    }
}
