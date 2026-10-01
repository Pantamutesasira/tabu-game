package org.example.tabu.ai;

import org.example.tabu.exception.AiException;
import org.example.tabu.model.Round;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OllamaTabuAITest {

    @Test
    void sendPlayerPromptReturnsModelResponse() {
        OllamaTabuAI ai = new OllamaTabuAI(prompt -> "That's a cat!");

        assertEquals("That's a cat!", ai.sendPlayerPrompt("What animal says meow?"));
    }

    @Test
    void sendPlayerPromptWrapsModelFailure() {
        OllamaTabuAI ai = new OllamaTabuAI(prompt -> {
            throw new RuntimeException("connection refused");
        });

        assertThrows(AiException.class, () -> ai.sendPlayerPrompt("hello"));
    }

    @Test
    void generateTabuTasksParsesValidJsonResponse() {
        OllamaTabuAI ai = new OllamaTabuAI(prompt -> """
                Sure, here are the cards:
                [
                  {"word": "cat", "forbiddenWords": ["meow", "pet", "tail", "whiskers", "fur"]},
                  {"word": "dog", "forbiddenWords": ["bark", "pet", "leash", "paw", "bone"]}
                ]
                """);

        List<TabuTaskDTO> tasks = ai.generateTabuTasks(2, Round.Difficulty.EASY);

        assertEquals(2, tasks.size());
        assertEquals("cat", tasks.get(0).word());
        assertEquals(5, tasks.get(0).forbiddenWords().size());
    }

    @Test
    void generateTabuTasksRejectsNonPositiveNumber() {
        OllamaTabuAI ai = new OllamaTabuAI(prompt -> "[]");

        assertThrows(AiException.class, () -> ai.generateTabuTasks(0, Round.Difficulty.EASY));
    }

    @Test
    void generateTabuTasksWrapsModelFailure() {
        OllamaTabuAI ai = new OllamaTabuAI(prompt -> {
            throw new RuntimeException("model unavailable");
        });

        assertThrows(AiException.class, () -> ai.generateTabuTasks(1, Round.Difficulty.HARD));
    }

    @Test
    void generateTabuTasksRejectsResponseWithoutJsonArray() {
        OllamaTabuAI ai = new OllamaTabuAI(prompt -> "I don't understand the request.");

        assertThrows(AiException.class, () -> ai.generateTabuTasks(1, Round.Difficulty.MIDDLE));
    }

    @Test
    void generateTabuTasksRejectsMalformedJson() {
        OllamaTabuAI ai = new OllamaTabuAI(prompt -> "[{\"word\": \"cat\", \"forbiddenWords\": [}]");

        assertThrows(AiException.class, () -> ai.generateTabuTasks(1, Round.Difficulty.EASY));
    }

    @Test
    void generateTabuTasksRejectsCardMissingFields() {
        OllamaTabuAI ai = new OllamaTabuAI(prompt -> "[{\"word\": \"cat\"}]");

        assertThrows(AiException.class, () -> ai.generateTabuTasks(1, Round.Difficulty.EASY));
    }

    @Test
    void generateTabuTasksRejectsWrongForbiddenWordCount() {
        OllamaTabuAI ai = new OllamaTabuAI(prompt ->
                "[{\"word\": \"cat\", \"forbiddenWords\": [\"meow\", \"pet\"]}]");

        assertThrows(AiException.class, () -> ai.generateTabuTasks(1, Round.Difficulty.EASY));
    }

    @Test
    void generateTabuTasksDeduplicatesRepeatedWords() {
        OllamaTabuAI ai = new OllamaTabuAI(prompt -> """
                [
                  {"word": "cat", "forbiddenWords": ["meow", "pet", "tail", "whiskers", "fur"]},
                  {"word": "CAT", "forbiddenWords": ["meow", "pet", "tail", "whiskers", "fur"]}
                ]
                """);

        List<TabuTaskDTO> tasks = ai.generateTabuTasks(2, Round.Difficulty.EASY);

        assertEquals(1, tasks.size());
    }

    @Test
    void generateTabuTasksRejectsEmptyArray() {
        OllamaTabuAI ai = new OllamaTabuAI(prompt -> "[]");

        assertThrows(AiException.class, () -> ai.generateTabuTasks(1, Round.Difficulty.EASY));
    }

    @Test
    void generateTabuTasksWorksForEveryDifficulty() {
        OllamaTabuAI ai = new OllamaTabuAI(prompt -> """
                [{"word": "x", "forbiddenWords": ["a", "b", "c", "d", "e"]}]
                """);

        for (Round.Difficulty difficulty : Round.Difficulty.values()) {
            assertTrue(ai.generateTabuTasks(1, difficulty).size() == 1);
        }
    }
}
