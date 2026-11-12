package org.example.tabu.rest;

import io.restassured.RestAssured;
import org.example.tabu.ai.TabuAI;
import org.example.tabu.dao.AbstractDaoIntegrationTest;
import org.junit.jupiter.api.AfterAll;

/**
 * Shared REST-assured setup: starts the {@link Server} against the Testcontainers MariaDB with an
 * injected {@link TabuAI} and points REST-assured at the Sprint 2 base path ({@link Server#BASE_PATH}).
 * Subclasses call {@link #startServer(TabuAI)} from their own {@code @BeforeAll}.
 */
abstract class AbstractRestIntegrationTest extends AbstractDaoIntegrationTest {

    private static final int PORT = 7001;

    protected static void startServer(TabuAI tabuAI) {
        Server.start(PORT, tabuAI);
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = PORT;
        RestAssured.basePath = Server.BASE_PATH;
    }

    @AfterAll
    static void stopServer() {
        Server.stop();
    }
}
