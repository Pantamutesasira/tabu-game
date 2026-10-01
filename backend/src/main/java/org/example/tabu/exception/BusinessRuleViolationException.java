package org.example.tabu.exception;

/**
 * Thrown when an operation would violate a domain rule, e.g. a solution attempt
 * referencing a non-existent player/round, or a player exceeding the max attempts
 * per tabu word.
 */
public class BusinessRuleViolationException extends RuntimeException {

    public BusinessRuleViolationException(String message) {
        super(message);
    }

    public BusinessRuleViolationException(String message, Throwable cause) {
        super(message, cause);
    }
}
