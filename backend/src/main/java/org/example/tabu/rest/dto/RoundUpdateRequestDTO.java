package org.example.tabu.rest.dto;

import org.example.tabu.model.Player;
import org.example.tabu.model.Round;

import java.time.LocalDateTime;
import java.util.UUID;

/** {@code PUT /rounds} request body: full round object, excluding tabu words. */
public record RoundUpdateRequestDTO(UUID id, LocalDateTime createdAt, UUID creatorId,
                                    Round.Difficulty difficulty, boolean active) {

    public void validate() {
        DtoValidation.requireNonNull(id, "id");
        DtoValidation.requireNonNull(createdAt, "createdAt");
        DtoValidation.requireNonNull(difficulty, "difficulty");
    }

    /** @param creator the already-resolved creator, or {@code null} when {@code creatorId} is absent */
    public Round toDomain(Player creator) {
        return new Round(id, createdAt, creator, difficulty, active);
    }
}
