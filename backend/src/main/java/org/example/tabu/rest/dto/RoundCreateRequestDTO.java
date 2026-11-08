package org.example.tabu.rest.dto;

import org.example.tabu.model.Round;

import java.util.UUID;

/** {@code POST /rounds} request body: creator + difficulty only, the server generates the cards. */
public class RoundCreateRequestDTO {

    private String creatorId;
    private String difficulty;

    public RoundCreateRequestDTO() {
    }

    public String getCreatorId() {
        return creatorId;
    }

    public void setCreatorId(String creatorId) {
        this.creatorId = creatorId;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public void validate() {
        DtoValidation.requireUuid(creatorId, "creatorId");
        DtoValidation.requireDifficulty(difficulty);
    }

    public UUID creatorIdAsUuid() {
        return UUID.fromString(creatorId);
    }

    public Round.Difficulty difficultyAsEnum() {
        return Round.Difficulty.valueOf(difficulty);
    }
}
