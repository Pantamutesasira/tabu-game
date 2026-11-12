package org.example.tabu.rest.handler;

import io.javalin.http.Context;
import org.example.tabu.exception.BusinessRuleViolationException;

import java.util.UUID;

/** Shared path/query parameter parsing helpers used by every resource handler. */
final class RestUtils {

    private RestUtils() {
    }

    static UUID pathUuid(Context ctx, String paramName) {
        String raw = ctx.pathParam(paramName);
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleViolationException(paramName + " must be a valid UUID");
        }
    }

    static UUID queryUuid(Context ctx, String paramName) {
        String raw = ctx.queryParam(paramName);
        if (raw == null) {
            return null;
        }
        try {
            return UUID.fromString(raw);
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleViolationException(paramName + " query parameter must be a valid UUID");
        }
    }

    static Integer queryInt(Context ctx, String paramName) {
        String raw = ctx.queryParam(paramName);
        if (raw == null) {
            return null;
        }
        try {
            return Integer.valueOf(raw);
        } catch (NumberFormatException e) {
            throw new BusinessRuleViolationException(paramName + " query parameter must be an integer");
        }
    }
}
