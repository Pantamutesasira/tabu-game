package org.example.tabu.rest;

import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.javalin.Javalin;
import io.javalin.json.JavalinJackson;
import io.javalin.router.JavalinDefaultRoutingApi;
import org.example.tabu.ai.OllamaTabuAI;
import org.example.tabu.ai.PromptValidator;
import org.example.tabu.ai.TabuAI;
import org.example.tabu.dao.Dao;
import org.example.tabu.dao.PlayerDaoImpl;
import org.example.tabu.dao.RoundDaoImpl;
import org.example.tabu.dao.SolutionAttemptDao;
import org.example.tabu.dao.SolutionAttemptDaoImpl;
import org.example.tabu.dao.TabuWordDao;
import org.example.tabu.dao.TabuWordDaoImpl;
import org.example.tabu.rest.exception.ApiExceptionMapper;
import org.example.tabu.rest.handler.PlayerHandler;
import org.example.tabu.rest.handler.RoundHandler;
import org.example.tabu.rest.handler.SolutionAttemptHandler;
import org.example.tabu.rest.handler.TabuWordHandler;
import org.example.tabu.rest.service.RoundCreationService;
import org.example.tabu.rest.service.SolutionAttemptService;

/** Statically start/stoppable REST API, per Sprint 2's testing requirement. */
public final class Server {

    /** Sprint 2: all endpoints live under http://localhost:8080/test/resources. */
    public static final String BASE_PATH = "/test/resources";

    private static Javalin app;

    private Server() {
    }

    public static synchronized void start(int port) {
        start(port, new OllamaTabuAI());
    }

    /** Package-private: lets fast tests inject a fake {@link TabuAI} instead of hitting real Ollama. */
    static synchronized void start(int port, TabuAI tabuAI) {
        if (app != null) {
            throw new IllegalStateException("Server already started");
        }
        // Javalin 7 requires all route/exception registration to happen on config.routes
        app = Javalin.create(config -> {
            ObjectMapper mapper = new ObjectMapper()
                    .registerModule(new JavaTimeModule())
                    .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            config.jsonMapper(new JavalinJackson(mapper, false));
            config.router.contextPath = BASE_PATH;
            config.bundledPlugins.enableCors(cors -> cors.addRule(rule -> rule.anyHost()));
            ApiExceptionMapper.register(config.routes);
            registerRoutes(config.routes, tabuAI);
            // The CORS plugin only adds response headers to already-matched routes; browsers still need
            // a matched route to answer the preflight OPTIONS request, so register a catch-all one.
            config.routes.options("/*", ctx -> ctx.status(200));
        });
        app.start(port);
    }

    public static synchronized void stop() {
        if (app != null) {
            app.stop();
            app = null;
        }
    }

    private static void registerRoutes(JavalinDefaultRoutingApi routes, TabuAI tabuAI) {
        Dao<Player> playerDao = new PlayerDaoImpl();
        Dao<Round> roundDao = new RoundDaoImpl();
        TabuWordDao tabuWordDao = new TabuWordDaoImpl();
        SolutionAttemptDao solutionAttemptDao = new SolutionAttemptDaoImpl();

        RoundCreationService roundCreationService = new RoundCreationService(
                roundDao, tabuWordDao, playerDao, tabuAI, RoundCreationService.TABU_CARDS_PER_ROUND);
        SolutionAttemptService solutionAttemptService = new SolutionAttemptService(
                solutionAttemptDao, tabuWordDao, playerDao, tabuAI, new PromptValidator());

        new PlayerHandler(playerDao).register(routes);
        new RoundHandler(roundDao, playerDao, roundCreationService).register(routes);
        new TabuWordHandler(tabuWordDao, roundDao).register(routes);
        new SolutionAttemptHandler(solutionAttemptService, solutionAttemptDao).register(routes);
    }
}
