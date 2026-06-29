package main.model.faculty;

import main.model.research.ResearchPaper;
import main.model.research.Researcher;

import java.io.Serializable;
import java.util.*;

/**
 * An academic school (e.g. School of IT, School of Business). Owns a list
 * of {@link Researcher}s affiliated with it and exposes "top researcher in
 * this school" / "all papers from this school" helpers that the manager
 * uses to produce rankings.
 */
public class School implements Serializable {
    private String name;
    private List<Researcher> researchers;

    public School() {
        researchers = new ArrayList<>();
    }

    public School(String name) {
        this.name = name; this.researchers = new ArrayList<>();
    }

    public void addResearcher(Researcher r) {
        if (!researchers.contains(r)) researchers.add(r);
    }

    public Researcher getTopResearcher() {
        Researcher top = null; int max = 0;
        for (Researcher r : researchers) {
            int total = 0;
            for (ResearchPaper p : r.getResearchPapers()) total += p.getCitations();
            if (total > max) { max = total; top = r; }
        }
        return top;
    }

    public List<ResearchPaper> getAllPapers() {
        List<ResearchPaper> all = new ArrayList<>();
        for (Researcher r : researchers) all.addAll(r.getResearchPapers());
        return all;
    }

    public void printAllPapers(Comparator<ResearchPaper> comparator) {
        List<ResearchPaper> all = getAllPapers();
        Collections.sort(all, comparator);
        System.out.println("=== All papers in " + name + " ===");
        for (ResearchPaper p : all) System.out.println("  " + p);
    }

    public String getName() {
        return name;
    }

    public List<Researcher> getResearchers() {
        return researchers;
    }

    @Override
    public String toString() {
        return "School: " + name;
    }

}

