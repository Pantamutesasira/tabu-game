package org.example.tabu.rest.mapper;

import org.example.tabu.model.SolutionAttempt;
import org.example.tabu.rest.dto.SolutionAttemptResponseDTO;

public final class SolutionAttemptMapper {

    private SolutionAttemptMapper() {
    }

    public static SolutionAttemptResponseDTO toResponseDTO(SolutionAttempt attempt) {
        return new SolutionAttemptResponseDTO(
                attempt.id().toString(),
                attempt.solved(),
                attempt.submittedAt().toString(),
                attempt.prompt(),
                attempt.aiResponse(),
                attempt.player().id().toString(),
                attempt.tabuWord().id().toString());
    }
}
