package org.example.tabu.rest;

import io.restassured.RestAssured;
import org.example.tabu.dao.AbstractDaoIntegrationTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

class RoundRestIntegrationTest extends AbstractDaoIntegrationTest {

    private static final int PORT = 7002;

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

    private String createPlayer(String name) {
        return given().contentType("application/json").body(Map.of("name", name))
                .when().post("/players")
                .then().statusCode(201).extract().path("id");
    }

    @Test
    void createRoundReturns201WithFiveGeneratedWords() {
        String creatorId = createPlayer("Alice");

        given()
                .contentType("application/json")
                .body(Map.of("creatorId", creatorId, "difficulty", "EASY"))
                .when().post("/rounds")
                .then()
                .statusCode(201)
                .body(matchesJsonSchemaInClasspath("schemas/round-with-words.schema.json"))
                .body("tabuWords", hasSize(5))
                .body("difficulty", equalTo("EASY"))
                .body("creatorId", equalTo(creatorId));
    }

    @Test
    void getListAndGetByIdExcludeWords() {
        String creatorId = createPlayer("Bob");
        String roundId = given().contentType("application/json")
                .body(Map.of("creatorId", creatorId, "difficulty", "MIDDLE"))
                .when().post("/rounds")
                .then().statusCode(201).extract().path("id");

        given().when().get("/rounds/{uuid}", roundId)
                .then().statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/round.schema.json"));

        given().when().get("/rounds")
                .then().statusCode(200);
    }

    @Test
    void putUpdatesActiveFlag() {
        String creatorId = createPlayer("Carol");
        Map<String, Object> created = given().contentType("application/json")
                .body(Map.of("creatorId", creatorId, "difficulty", "HARD"))
                .when().post("/rounds")
                .then().statusCode(201).extract().jsonPath().getMap("$");

        Map<String, Object> updateBody = Map.of(
                "id", created.get("id"),
                "createdAt", created.get("createdAt"),
                "creatorId", creatorId,
                "difficulty", "HARD",
                "active", true);

        given().contentType("application/json").body(updateBody)
                .when().put("/rounds")
                .then().statusCode(200);

        given().when().get("/rounds/{uuid}", created.get("id"))
                .then().statusCode(200).body("active", equalTo(true));
    }

    @Test
    void deleteRoundCascadesToItsTabuWords() {
        String creatorId = createPlayer("Dave");
        Map<String, Object> created = given().contentType("application/json")
                .body(Map.of("creatorId", creatorId, "difficulty", "EASY"))
                .when().post("/rounds")
                .then().statusCode(201).extract().jsonPath().getMap("$");

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> words = (List<Map<String, Object>>) created.get("tabuWords");
        String firstWordId = (String) words.get(0).get("id");

        given().when().delete("/rounds/{uuid}", created.get("id"))
                .then().statusCode(200);

        given().when().get("/tabuwords/{uuid}", firstWordId)
                .then().statusCode(404);
    }

    @Test
    void createRoundWithInvalidDifficultyReturns400() {
        String creatorId = createPlayer("Eve");

        given().contentType("application/json")
                .body(Map.of("creatorId", creatorId, "difficulty", "INSANE"))
                .when().post("/rounds")
                .then().statusCode(400)
                .body(matchesJsonSchemaInClasspath("schemas/error-response.schema.json"));
    }

    @Test
    void createRoundWithNonexistentCreatorReturns400() {
        given().contentType("application/json")
                .body(Map.of("creatorId", UUID.randomUUID().toString(), "difficulty", "EASY"))
                .when().post("/rounds")
                .then().statusCode(400)
                .body(matchesJsonSchemaInClasspath("schemas/error-response.schema.json"));
    }
}
