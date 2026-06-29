package main.exception;

/**
 * Thrown when registering a student for an additional course would push the
 * student's total credit load above the per-semester limit of 21 credits.
 */
public class CreditLimitException extends Exception {
    public CreditLimitException(String message) { super(message); }
}
