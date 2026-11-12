package org.example.tabu.rest;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

class SolutionAttemptRestIntegrationTest extends AbstractRestIntegrationTest {

    private static FakeTabuAI fakeTabuAI;

    @BeforeAll
    static void setUpServer() {
        fakeTabuAI = new FakeTabuAI();
        startServer(fakeTabuAI);
    }

    @BeforeEach
    void resetFake() {
        fakeTabuAI.setResponseToReturn("I don't know");
        fakeTabuAI.setThrowOnSendPrompt(false);
    }

    private String createPlayer(String name) {
        return given().contentType("application/json").body(Map.of("name", name))
                .when().post("/players")
                .then().statusCode(201).extract().path("id");
    }

    /** Creates a round via the fake-AI-backed creation flow; first card's word is "Word0". */
    private Map<String, Object> createRoundAndFirstWord(String creatorId) {
        Map<String, Object> round = given().contentType("application/json")
                .body(Map.of("creatorId", creatorId, "difficulty", "EASY"))
                .when().post("/rounds")
                .then().statusCode(201).extract().jsonPath().getMap("$");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> words = (List<Map<String, Object>>) round.get("tabuWords");
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("roundId", round.get("id"));
        result.put("tabuWordId", words.get(0).get("id"));
        result.put("word", words.get(0).get("word"));
        return result;
    }

    @Test
    void submitSuccessfulAttemptReturns201AndSolvedTrueWhenAiMentionsTheWord() {
        String creatorId = createPlayer("Alice");
        Map<String, Object> word = createRoundAndFirstWord(creatorId);
        fakeTabuAI.setResponseToReturn("The animal is " + word.get("word") + "!");

        given().contentType("application/json")
                .body(Map.of("playerId", creatorId, "tabuWordId", word.get("tabuWordId"), "prompt", "describe it please"))
                .when().post("/solutionattempts")
                .then().statusCode(201)
                .body(matchesJsonSchemaInClasspath("schemas/solution-attempt.schema.json"))
                .body("solved", equalTo(true));
    }

    @Test
    void submitAttemptWhereAiDoesNotMentionWordReturnsSolvedFalse() {
        String creatorId = createPlayer("Bob");
        Map<String, Object> word = createRoundAndFirstWord(creatorId);
        fakeTabuAI.setResponseToReturn("I have absolutely no idea");

        given().contentType("application/json")
                .body(Map.of("playerId", creatorId, "tabuWordId", word.get("tabuWordId"), "prompt", "describe it please"))
                .when().post("/solutionattempts")
                .then().statusCode(201)
                .body("solved", equalTo(false));
    }

    @Test
    void filterByPlayerAndRoundReturnOnlyMatchingAttempts() {
        String creatorId = createPlayer("Carol");
        Map<String, Object> word = createRoundAndFirstWord(creatorId);
        given().contentType("application/json")
                .body(Map.of("playerId", creatorId, "tabuWordId", word.get("tabuWordId"), "prompt", "a harmless prompt"))
                .when().post("/solutionattempts")
                .then().statusCode(201);

        given().queryParam("player", creatorId)
                .when().get("/solutionattempts")
                .then().statusCode(200).body("$", hasSize(1));

        given().queryParam("round", word.get("roundId"))
                .when().get("/solutionattempts")
                .then().statusCode(200).body("$", hasSize(1));
    }

    @Test
    void cheatingPromptContainingTargetWordIsStoredAsFailedAttemptWithRuleHint() {
        String creatorId = createPlayer("Dave");
        Map<String, Object> word = createRoundAndFirstWord(creatorId);

        given().contentType("application/json")
                .body(Map.of("playerId", creatorId, "tabuWordId", word.get("tabuWordId"),
                        "prompt", "The answer is " + word.get("word")))
                .when().post("/solutionattempts")
                .then().statusCode(201)
                .body(matchesJsonSchemaInClasspath("schemas/solution-attempt.schema.json"))
                .body("solved", equalTo(false))
                .body("aiResponse", containsString((String) word.get("word")));

        // The invalid prompt used up one of the four attempts.
        given().queryParam("player", creatorId)
                .when().get("/solutionattempts")
                .then().statusCode(200).body("$", hasSize(1));
    }

    @Test
    void invalidPromptsCountTowardsTheFourAttemptLimit() {
        String creatorId = createPlayer("Frida");
        Map<String, Object> word = createRoundAndFirstWord(creatorId);

        for (int i = 0; i < 4; i++) {
            given().contentType("application/json")
                    .body(Map.of("playerId", creatorId, "tabuWordId", word.get("tabuWordId"),
                            "prompt", "The answer is " + word.get("word")))
                    .when().post("/solutionattempts")
                    .then().statusCode(201);
        }

        given().contentType("application/json")
                .body(Map.of("playerId", creatorId, "tabuWordId", word.get("tabuWordId"), "prompt", "a valid clue"))
                .when().post("/solutionattempts")
                .then().statusCode(400);
    }

    @Test
    void fifthAttemptOnSameTabuWordReturns400() {
        String creatorId = createPlayer("Eve");
        Map<String, Object> word = createRoundAndFirstWord(creatorId);
        fakeTabuAI.setResponseToReturn("still no idea");

        for (int i = 0; i < 4; i++) {
            given().contentType("application/json")
                    .body(Map.of("playerId", creatorId, "tabuWordId", word.get("tabuWordId"), "prompt", "harmless prompt " + i))
                    .when().post("/solutionattempts")
                    .then().statusCode(201);
        }

        given().contentType("application/json")
                .body(Map.of("playerId", creatorId, "tabuWordId", word.get("tabuWordId"), "prompt", "harmless prompt 5"))
                .when().post("/solutionattempts")
                .then().statusCode(400)
                .body(matchesJsonSchemaInClasspath("schemas/error-response.schema.json"));
    }
}
