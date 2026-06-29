package main.model.research;

import java.io.Serializable;
import java.util.*;

/**
 * The state behind the {@link Researcher} interface: a paper list, a project
 * list, and a cached h-index. Recomputed automatically on every new paper.
 *
 * <p>Lives as a stand-alone object so the same logic can be reused by every
 * type that wants to be a researcher — {@link main.model.user.Teacher},
 * {@link main.model.user.Student}, or any future class — without code
 * duplication.
 */
public class ResearcherProfile implements Serializable {
    private int hIndex;
    private List<ResearchPaper> papers;
    private List<ResearchProject> projects;

    public ResearcherProfile() {
        papers = new ArrayList<>(); projects = new ArrayList<>(); hIndex = 0;
    }

    /**
     * Compute the h-index: the largest n such that at least n papers have
     * been cited at least n times each. Implemented by sorting citation counts
     * ascending and scanning from the high end.
     */
    public int calculateHIndex() {
        int n = papers.size();
        int[] citations = new int[n];
        for (int i = 0; i < n; i++) citations[i] = papers.get(i).getCitations();
        Arrays.sort(citations);
        int h = 0;
        for (int i = n - 1; i >= 0; i--) {
            if (citations[i] >= (n - i)) h = n - i; else break;
        }
        this.hIndex = h;
        return h;
    }

    public void addPaper(ResearchPaper paper) {
        papers.add(paper); calculateHIndex();
    }

    public void addProject(ResearchProject project) {
        if (!projects.contains(project)) projects.add(project);
    }

    public List<ResearchPaper> getAllPapers() {
        return papers;
    }

    public List<ResearchProject> getProjects() {
        return projects;
    }

    public int getHIndex() {
        return hIndex;
    }

}