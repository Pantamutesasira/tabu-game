package org.example.tabu.model;

import java.time.LocalDateTime;
import java.util.UUID;

public record SolutionAttempt(UUID id, boolean solved, LocalDateTime submittedAt, String prompt,
                               String aiResponse, Player player, TabuWord tabuWord) {
}
