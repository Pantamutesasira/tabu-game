package org.example.tabu.rest.exception;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.javalin.http.HttpResponseException;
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
        routes.exception(JsonProcessingException.class, (e, ctx) -> respond(ctx, 400, "Ungültiger JSON-Body."));
        routes.exception(BusinessRuleViolationException.class, (e, ctx) -> respond(ctx, 400, e.getMessage()));
        routes.exception(EntityNotFoundException.class, (e, ctx) -> respond(ctx, 404, e.getMessage()));
        routes.exception(AiException.class, (e, ctx) -> respond(ctx, 500, "Die KI ist gerade nicht erreichbar."));
        routes.exception(DaoException.class, (e, ctx) -> respond(ctx, 500, "Interner Serverfehler."));
        // Javalin's own errors (unknown route, unsupported media type, ...) keep their status instead of
        // falling into the 500 catch-all below, and still use the API's single error body shape.
        routes.exception(HttpResponseException.class, (e, ctx) -> respond(ctx, e.getStatus(), e.getMessage()));
        routes.exception(Exception.class, (e, ctx) -> respond(ctx, 500, "Interner Serverfehler."));
    }

    private static void respond(io.javalin.http.Context ctx, int status, String message) {
        ctx.status(status).json(new ErrorResponseDTO(message));
    }
}
