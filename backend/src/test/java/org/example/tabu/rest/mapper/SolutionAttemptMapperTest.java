package org.example.tabu.rest.mapper;

import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
import org.example.tabu.model.SolutionAttempt;
import org.example.tabu.model.TabuWord;
import org.example.tabu.rest.dto.SolutionAttemptResponseDTO;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SolutionAttemptMapperTest {

    @Test
    void toResponseDTORoundTripsFields() {
        Player player = new Player(UUID.randomUUID(), "Alice");
        Round round = new Round(UUID.randomUUID(), LocalDateTime.now(), player, Round.Difficulty.EASY, true);
        TabuWord tabuWord = new TabuWord(UUID.randomUUID(), "Elephant", List.of("Trunk", "Grey", "Africa", "Zoo", "Tusk"), 0, round);
        LocalDateTime submittedAt = LocalDateTime.now();
        SolutionAttempt attempt = new SolutionAttempt(UUID.randomUUID(), true, submittedAt, "describe it",
                "It's an elephant", player, tabuWord);

        SolutionAttemptResponseDTO dto = SolutionAttemptMapper.toResponseDTO(attempt);

        assertEquals(attempt.id().toString(), dto.getId());
        assertEquals(true, dto.isSolved());
        assertEquals(submittedAt.toString(), dto.getSubmittedAt());
        assertEquals("describe it", dto.getPrompt());
        assertEquals("It's an elephant", dto.getAiResponse());
        assertEquals(player.id().toString(), dto.getPlayerId());
        assertEquals(tabuWord.id().toString(), dto.getTabuWordId());
    }
}
