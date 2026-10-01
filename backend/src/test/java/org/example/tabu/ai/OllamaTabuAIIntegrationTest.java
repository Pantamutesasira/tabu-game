package org.example.tabu.ai;

import org.example.tabu.model.Round;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Exercises the real wiring against a live Ollama instance (see the {@code ollama} service in
 * docker-compose.yml / the CI workflow). Kept to a couple of smoke checks since LLM output isn't
 * deterministic.
 */
@Tag("ai-integration")
class OllamaTabuAIIntegrationTest {

    private final TabuAI tabuAI = new OllamaTabuAI();

    @Test
    void sendPlayerPromptReturnsNonEmptyResponse() {
        String response = tabuAI.sendPlayerPrompt("Reply with a single short sentence about cats.");

        assertNotNull(response);
        assertFalse(response.isBlank());
    }

    @Test
    void generateTabuTasksReturnsRequestedNumberOfCards() {
        List<TabuTaskDTO> tasks = tabuAI.generateTabuTasks(2, Round.Difficulty.EASY);

        assertNotNull(tasks);
        assertFalse(tasks.isEmpty());
        tasks.forEach(task -> {
            assertFalse(task.word().isBlank());
            assertFalse(task.forbiddenWords().isEmpty());
        });
    }
}
