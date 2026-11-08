package org.example.tabu.rest;

import io.restassured.RestAssured;
import org.example.tabu.dao.AbstractDaoIntegrationTest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;

class PlayerRestIntegrationTest extends AbstractDaoIntegrationTest {

    private static final int PORT = 7001;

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
    void createPlayerReturns201WithSchemaValidBody() {
        given()
                .contentType("application/json")
                .body(Map.of("name", "Alice"))
                .when().post("/players")
                .then()
                .statusCode(201)
                .body(matchesJsonSchemaInClasspath("schemas/player.schema.json"))
                .body("name", equalTo("Alice"));
    }

    @Test
    void createPlayerWithBlankNameReturns400() {
        given()
                .contentType("application/json")
                .body(Map.of("name", " "))
                .when().post("/players")
                .then()
                .statusCode(400)
                .body(matchesJsonSchemaInClasspath("schemas/error-response.schema.json"));
    }

    @Test
    void getByIdReturns200ForExistingPlayer() {
        String id = given().contentType("application/json").body(Map.of("name", "Bob"))
                .when().post("/players")
                .then().statusCode(201).extract().path("id");

        given().when().get("/players/{uuid}", id)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/player.schema.json"))
                .body("id", equalTo(id));
    }

    @Test
    void getByIdReturns404ForNonexistentPlayer() {
        given().when().get("/players/{uuid}", UUID.randomUUID())
                .then()
                .statusCode(404)
                .body(matchesJsonSchemaInClasspath("schemas/error-response.schema.json"));
    }

    @Test
    void listReturns200WithArrayOfPlayers() {
        given().contentType("application/json").body(Map.of("name", "Carol"))
                .when().post("/players").then().statusCode(201);

        given().when().get("/players")
                .then().statusCode(200);
    }

    @Test
    void updatePlayerReturns200AndPersistsNewName() {
        String id = given().contentType("application/json").body(Map.of("name", "Dave"))
                .when().post("/players")
                .then().statusCode(201).extract().path("id");

        given().contentType("application/json").body(Map.of("id", id, "name", "David"))
                .when().put("/players")
                .then().statusCode(200);

        given().when().get("/players/{uuid}", id)
                .then().statusCode(200).body("name", equalTo("David"));
    }

    @Test
    void updateWithBlankNameReturns400() {
        String id = given().contentType("application/json").body(Map.of("name", "Eve"))
                .when().post("/players")
                .then().statusCode(201).extract().path("id");

        given().contentType("application/json").body(Map.of("id", id, "name", ""))
                .when().put("/players")
                .then().statusCode(400)
                .body(matchesJsonSchemaInClasspath("schemas/error-response.schema.json"));
    }

    @Test
    void deletePlayerReturns200ThenSubsequentGetReturns404() {
        String id = given().contentType("application/json").body(Map.of("name", "Frank"))
                .when().post("/players")
                .then().statusCode(201).extract().path("id");

        given().when().delete("/players/{uuid}", id)
                .then().statusCode(200);

        given().when().get("/players/{uuid}", id)
                .then().statusCode(404);
    }

    @Test
    void deleteNonexistentPlayerReturns404() {
        given().when().delete("/players/{uuid}", UUID.randomUUID())
                .then().statusCode(404)
                .body(matchesJsonSchemaInClasspath("schemas/error-response.schema.json"));
    }
}
