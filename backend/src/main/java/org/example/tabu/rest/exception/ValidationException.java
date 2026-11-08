package org.example.tabu.rest.exception;

/**
 * Thrown when an incoming request body fails DTO-level validation, or references
 * (by id, inside the body) an entity that does not exist. Always mapped to HTTP 400.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
