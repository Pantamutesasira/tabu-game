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

class TabuWordRestIntegrationTest extends AbstractDaoIntegrationTest {

    private static final int PORT = 7003;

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

    private Map<String, Object> createRoundWithWords(String difficulty) {
        String creatorId = createPlayer("Creator-" + UUID.randomUUID());
        return given().contentType("application/json")
                .body(Map.of("creatorId", creatorId, "difficulty", difficulty))
                .when().post("/rounds")
                .then().statusCode(201).extract().jsonPath().getMap("$");
    }

    @Test
    void createTabuWordReturns201WithSchemaValidBody() {
        Map<String, Object> round = createRoundWithWords("EASY");
        String roundId = (String) round.get("id");

        given().contentType("application/json")
                .body(Map.of("word", "Cat", "forbiddenWords", List.of("Meow", "Pet"), "roundIndex", 99, "roundId", roundId))
                .when().post("/tabuwords")
                .then().statusCode(201)
                .body(matchesJsonSchemaInClasspath("schemas/tabu-word.schema.json"))
                .body("word", equalTo("Cat"));
    }

    @Test
    void createTabuWordWithMissingWordReturns400() {
        Map<String, Object> round = createRoundWithWords("EASY");
        String roundId = (String) round.get("id");

        given().contentType("application/json")
                .body(Map.of("forbiddenWords", List.of("Meow"), "roundIndex", 0, "roundId", roundId))
                .when().post("/tabuwords")
                .then().statusCode(400)
                .body(matchesJsonSchemaInClasspath("schemas/error-response.schema.json"));
    }

    @Test
    void createTabuWordWithMissingRoundIdReturns400() {
        given().contentType("application/json")
                .body(Map.of("word", "Dog", "forbiddenWords", List.of("Bark"), "roundIndex", 0))
                .when().post("/tabuwords")
                .then().statusCode(400)
                .body(matchesJsonSchemaInClasspath("schemas/error-response.schema.json"));
    }

    @Test
    void createTabuWordWithNonexistentRoundIdReturns400() {
        given().contentType("application/json")
                .body(Map.of("word", "Dog", "forbiddenWords", List.of("Bark"), "roundIndex", 0,
                        "roundId", UUID.randomUUID().toString()))
                .when().post("/tabuwords")
                .then().statusCode(400)
                .body(matchesJsonSchemaInClasspath("schemas/error-response.schema.json"));
    }

    @Test
    void getByIdReturns200ThenUpdateThenDelete() {
        Map<String, Object> round = createRoundWithWords("EASY");
        String roundId = (String) round.get("id");
        String wordId = given().contentType("application/json")
                .body(Map.of("word", "Fish", "forbiddenWords", List.of("Swim"), "roundIndex", 50, "roundId", roundId))
                .when().post("/tabuwords")
                .then().statusCode(201).extract().path("id");

        given().when().get("/tabuwords/{uuid}", wordId)
                .then().statusCode(200).body(matchesJsonSchemaInClasspath("schemas/tabu-word.schema.json"));

        given().contentType("application/json")
                .body(Map.of("id", wordId, "word", "Shark", "forbiddenWords", List.of("Teeth"), "roundIndex", 50, "roundId", roundId))
                .when().put("/tabuwords")
                .then().statusCode(200);

        given().when().get("/tabuwords/{uuid}", wordId)
                .then().statusCode(200).body("word", equalTo("Shark"));

        given().when().delete("/tabuwords/{uuid}", wordId)
                .then().statusCode(200);

        given().when().get("/tabuwords/{uuid}", wordId)
                .then().statusCode(404);
    }

    @Test
    void getByIdReturns404ForNonexistentWord() {
        given().when().get("/tabuwords/{uuid}", UUID.randomUUID())
                .then().statusCode(404)
                .body(matchesJsonSchemaInClasspath("schemas/error-response.schema.json"));
    }

    @Test
    void listFilteredByRoundReturnsOnlyThatRoundsWords() {
        Map<String, Object> roundA = createRoundWithWords("EASY");
        createRoundWithWords("HARD");

        given().queryParam("round", roundA.get("id"))
                .when().get("/tabuwords")
                .then().statusCode(200).body("$", hasSize(5));
    }

    @Test
    void listFilteredByIndexReturnsOnlyMatchingWords() {
        Map<String, Object> round = createRoundWithWords("MIDDLE");

        given().queryParam("round", round.get("id")).queryParam("index", 0)
                .when().get("/tabuwords")
                .then().statusCode(200).body("$", hasSize(1)).body("[0].roundIndex", equalTo(0));
    }
}
