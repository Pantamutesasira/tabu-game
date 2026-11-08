package org.example.tabu.rest;

import io.restassured.RestAssured;
import org.example.tabu.dao.AbstractDaoIntegrationTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

/**
 * Lightweight checks of {@link org.example.tabu.rest.exception.ApiExceptionMapper} paths
 * not already exercised incidentally by the resource-specific integration tests.
 */
class ApiExceptionMapperTest extends AbstractDaoIntegrationTest {

    private static final int PORT = 7005;

    @BeforeAll
    static void startServer() {
        Server.start(PORT, new FakeTabuAI());
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = PORT;
    }

    @AfterAll
    static void stopServer() {
        Server.stop();
    }

    @Test
    void malformedJsonBodyReturns400WithExpectedMessage() {
        given()
                .contentType("application/json")
                .body("{ this is not valid json")
                .when().post("/players")
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath("schemas/error-response.schema.json"))
                .body("error", equalTo("Malformed JSON request body"));
    }

    @Test
    void unknownRoundIdReturns404WithExpectedSchema() {
        given()
                .when().get("/rounds/{uuid}", UUID.randomUUID())
                .then()
                .statusCode(404)
                .body(matchesJsonSchemaInClasspath("schemas/error-response.schema.json"));
    }
}
