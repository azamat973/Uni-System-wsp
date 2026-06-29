package main.model.research;

import main.exception.NotResearcherException;
import main.model.user.User;

import java.io.Serializable;
import java.util.*;

/**
 * A multi-author research project. Has a topic, a list of papers produced
 * by the project, and a list of participating {@link Researcher}s. Attempting
 * to add a {@code null} participant throws {@link NotResearcherException};
 * the language's type system handles the more general "not-a-researcher"
 * case at compile time.
 */
public class ResearchProject implements Serializable {
    private String topic;
    private List<ResearchPaper> papers;
    private List<Researcher> participants;

    public ResearchProject() {
        papers = new ArrayList<>(); participants = new ArrayList<>();
    }

    public ResearchProject(String topic) {
        this.topic = topic; this.papers = new ArrayList<>(); this.participants = new ArrayList<>();
    }

    public void addParticipant(Researcher researcher) throws NotResearcherException {
        if (researcher == null) throw new NotResearcherException("Cannot add null participant");
        participants.add(researcher);
        researcher.joinProject(this);
        System.out.println(((User) researcher).getName() + " joined project: " + topic);
    }
    public void addPaper(ResearchPaper paper) {
        papers.add(paper);
    }

    public List<Researcher> getParticipants() {
        return participants;
    }

    public List<ResearchPaper> getPapers() {
        return papers;
    }

    public String getTopic() {
        return topic;
    }

    @Override
    public String toString() {
        return "Project: " + topic + " | Participants: " + participants.size() + " | Papers: " + papers.size();
    }

}
