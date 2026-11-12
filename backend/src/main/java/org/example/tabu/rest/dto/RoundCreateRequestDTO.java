package org.example.tabu.rest.dto;

import org.example.tabu.model.Round;

import java.util.UUID;

/** {@code POST /rounds} request body: creator + difficulty only, the server generates the cards. */
public record RoundCreateRequestDTO(UUID creatorId, Round.Difficulty difficulty) {

    public void validate() {
        DtoValidation.requireNonNull(creatorId, "creatorId");
        DtoValidation.requireNonNull(difficulty, "difficulty");
    }
}
