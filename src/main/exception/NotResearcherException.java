package main.exception;

/**
 * Thrown when an entity that is not a {@code Researcher} attempts to join a
 * {@code ResearchProject}. In a strictly-typed system the compiler already
 * prevents most misuse, so this exception primarily guards null parameters
 * and reflective edge-cases.
 */
public class NotResearcherException extends Exception {
    public NotResearcherException(String message) { super(message); }
}
