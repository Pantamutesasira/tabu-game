package org.example.tabu.rest.dto;

import org.example.tabu.model.Round;
import org.example.tabu.rest.exception.ValidationException;

import java.util.UUID;

/** Small shared validation helpers used by every request DTO's {@code validate()} method. */
final class DtoValidation {

    private DtoValidation() {
    }

    static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " must not be blank");
        }
    }

    static UUID requireUuid(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " is required");
        }
        return parseUuid(value, fieldName);
    }

    static UUID optionalUuid(String value, String fieldName) {
        if (value == null) {
            return null;
        }
        return parseUuid(value, fieldName);
    }

    private static UUID parseUuid(String value, String fieldName) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(fieldName + " must be a valid UUID");
        }
    }

    static Round.Difficulty requireDifficulty(String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("difficulty is required");
        }
        try {
            return Round.Difficulty.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new ValidationException("difficulty must be one of EASY, MIDDLE, HARD");
        }
    }
}
