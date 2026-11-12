package org.example.tabu.rest.dto;

import org.example.tabu.exception.BusinessRuleViolationException;

/**
 * Small shared checks used by the request records' {@code validate()} methods. Malformed ids,
 * enums and timestamps never get this far: Jackson rejects them while parsing the body, which the
 * exception mapper turns into a 400.
 */
final class DtoValidation {

    private DtoValidation() {
    }

    static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleViolationException(fieldName + " must not be blank");
        }
    }

    static void requireNonNull(Object value, String fieldName) {
        if (value == null) {
            throw new BusinessRuleViolationException(fieldName + " is required");
        }
    }
}
