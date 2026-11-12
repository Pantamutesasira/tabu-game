package org.example.tabu.rest.dto;

import org.example.tabu.model.SolutionAttempt;

import java.util.UUID;

public record SolutionAttemptResponseDTO(UUID id, boolean solved, String submittedAt, String prompt,
                                         String aiResponse, UUID playerId, UUID tabuWordId) {

    public static SolutionAttemptResponseDTO from(SolutionAttempt attempt) {
        return new SolutionAttemptResponseDTO(
                attempt.id(),
                attempt.solved(),
                attempt.submittedAt().toString(),
                attempt.prompt(),
                attempt.aiResponse(),
                attempt.player().id(),
                attempt.tabuWord().id());
    }
}
