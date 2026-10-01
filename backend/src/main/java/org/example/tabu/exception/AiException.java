package org.example.tabu.exception;

/** Wraps any failure talking to the AI model or parsing its response. */
public class AiException extends RuntimeException {

    public AiException(String message, Throwable cause) {
        super(message, cause);
    }

    public AiException(String message) {
        super(message);
    }
}
