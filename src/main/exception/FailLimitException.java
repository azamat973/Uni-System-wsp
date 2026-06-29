package main.exception;

/**
 * Thrown when a student is detected to have failed more than three courses,
 * which (per the academic regulations modelled here) bars them from further
 * action until the situation is resolved.
 */
public class FailLimitException extends Exception {
    public FailLimitException(String message) { super(message); }
}
