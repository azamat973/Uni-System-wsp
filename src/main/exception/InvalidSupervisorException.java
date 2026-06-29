package main.exception;

/**
 * Thrown when a 4th-year student tries to set a research supervisor whose
 * h-index is below 3 — the minimum bar for supervising a diploma-level
 * project per the academic rules.
 */
public class InvalidSupervisorException extends Exception {
    public InvalidSupervisorException(String message) { super(message); }
}
