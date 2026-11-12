package org.example.tabu.rest.dto;

import java.util.UUID;

/** {@code POST /solutionattempts} request body. {@code solved}/{@code aiResponse} are always server-set. */
public record SolutionAttemptRequestDTO(UUID playerId, UUID tabuWordId, String prompt) {

    public void validate() {
        DtoValidation.requireNonNull(playerId, "playerId");
        DtoValidation.requireNonNull(tabuWordId, "tabuWordId");
        DtoValidation.requireNonBlank(prompt, "prompt");
    }
}
