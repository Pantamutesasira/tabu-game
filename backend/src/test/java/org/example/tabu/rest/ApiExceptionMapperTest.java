package org.example.tabu.rest;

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
class ApiExceptionMapperTest extends AbstractRestIntegrationTest {

    @BeforeAll
    static void setUpServer() {
        startServer(new FakeTabuAI());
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
                .body("error", equalTo("Ungültiger JSON-Body."));
    }

    @Test
    void unknownRouteReturns404NotA500() {
        given()
                .when().get("/does-not-exist")
                .then()
                .statusCode(404)
                .body(matchesJsonSchemaInClasspath("schemas/error-response.schema.json"));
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
