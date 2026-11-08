package org.example.tabu.rest.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.javalin.router.JavalinDefaultRoutingApi;
import org.example.tabu.exception.AiException;
import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.exception.DaoException;
import org.example.tabu.exception.EntityNotFoundException;
import org.example.tabu.rest.dto.ErrorResponseDTO;

/**
 * Central exception-to-HTTP-status mapping. Javalin 7 requires exception mappers to be
 * registered on {@code config.routes} inside the {@code Javalin.create(config -> ...)} block
 * (the old {@code app.exception(...)} instance method no longer exists).
 */
public final class ApiExceptionMapper {

    private ApiExceptionMapper() {
    }

    public static void register(JavalinDefaultRoutingApi routes) {
        routes.exception(ValidationException.class, (e, ctx) -> respond(ctx, 400, e.getMessage()));
        routes.exception(JsonProcessingException.class, (e, ctx) -> respond(ctx, 400, "Malformed JSON request body"));
        routes.exception(BusinessRuleViolationException.class, (e, ctx) -> respond(ctx, 400, e.getMessage()));
        routes.exception(EntityNotFoundException.class, (e, ctx) -> respond(ctx, 404, e.getMessage()));
        routes.exception(AiException.class, (e, ctx) -> respond(ctx, 500, "AI service is currently unavailable"));
        routes.exception(DaoException.class, (e, ctx) -> respond(ctx, 500, "Internal server error"));
        routes.exception(Exception.class, (e, ctx) -> respond(ctx, 500, "Internal server error"));
    }

    private static void respond(io.javalin.http.Context ctx, int status, String message) {
        ctx.status(status).json(new ErrorResponseDTO(message));
    }
}
