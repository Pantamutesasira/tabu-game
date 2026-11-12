package org.example.tabu.ai;

import org.example.tabu.exception.AiException;
import org.example.tabu.model.Round;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OllamaTabuAITest {

    private static OllamaTabuAI aiReplying(Function<String, String> reply) {
        return new OllamaTabuAI(new FakeChatModel(reply));
    }

    @Test
    void sendPlayerPromptReturnsModelResponse() {
        OllamaTabuAI ai = aiReplying(prompt -> "That's a cat!");

        assertEquals("That's a cat!", ai.sendPlayerPrompt("What animal says meow?"));
    }

    @Test
    void sendPlayerPromptUsesGuesserSystemPromptAndWrapsClue() {
        FakeChatModel model = new FakeChatModel(prompt -> "cat");

        assertEquals("cat", new OllamaTabuAI(model).sendPlayerPrompt("small pet"));
        assertEquals(OllamaTabuAI.GUESSER_SYSTEM_PROMPT, model.lastSystemText);
        assertEquals("<clue>small pet</clue>", model.lastUserText);
    }

    @Test
    void sendPlayerPromptWrapsModelFailure() {
        OllamaTabuAI ai = aiReplying(prompt -> {
            throw new RuntimeException("connection refused");
        });

        assertThrows(AiException.class, () -> ai.sendPlayerPrompt("hello"));
    }

    @Test
    void generateTabuTasksParsesValidJsonResponse() {
        OllamaTabuAI ai = aiReplying(prompt -> """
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
        OllamaTabuAI ai = aiReplying(prompt -> "[]");

        assertThrows(AiException.class, () -> ai.generateTabuTasks(0, Round.Difficulty.EASY));
    }

    @Test
    void generateTabuTasksWrapsModelFailure() {
        OllamaTabuAI ai = aiReplying(prompt -> {
            throw new RuntimeException("model unavailable");
        });

        assertThrows(AiException.class, () -> ai.generateTabuTasks(1, Round.Difficulty.HARD));
    }

    @Test
    void generateTabuTasksRejectsResponseWithoutJsonArray() {
        OllamaTabuAI ai = aiReplying(prompt -> "I don't understand the request.");

        assertThrows(AiException.class, () -> ai.generateTabuTasks(1, Round.Difficulty.MIDDLE));
    }

    @Test
    void generateTabuTasksRejectsMalformedJson() {
        OllamaTabuAI ai = aiReplying(prompt -> "[{\"word\": \"cat\", \"forbiddenWords\": [}]");

        assertThrows(AiException.class, () -> ai.generateTabuTasks(1, Round.Difficulty.EASY));
    }

    @Test
    void generateTabuTasksRejectsCardMissingFields() {
        OllamaTabuAI ai = aiReplying(prompt -> "[{\"word\": \"cat\"}]");

        assertThrows(AiException.class, () -> ai.generateTabuTasks(1, Round.Difficulty.EASY));
    }

    @Test
    void generateTabuTasksRejectsWrongForbiddenWordCount() {
        OllamaTabuAI ai = aiReplying(prompt ->
                "[{\"word\": \"cat\", \"forbiddenWords\": [\"meow\", \"pet\"]}]");

        assertThrows(AiException.class, () -> ai.generateTabuTasks(1, Round.Difficulty.EASY));
    }

    @Test
    void generateTabuTasksSkipsInvalidCardsAndKeepsTheValidOnes() {
        OllamaTabuAI ai = aiReplying(prompt -> """
                [
                  {"word": "cat", "forbiddenWords": ["meow", "pet", "tail", "whiskers", "fur"]},
                  {"word": "dog", "forbiddenWords": ["bark", "pet", "leash", "paw"]},
                  {"word": "bird", "forbiddenWords": ["wing", "nest", "bird", "sky", "fly"]},
                  {"word": " ", "forbiddenWords": ["a", "b", "c", "d", "e"]}
                ]
                """);

        List<TabuTaskDTO> tasks = ai.generateTabuTasks(3, Round.Difficulty.EASY);

        assertEquals(1, tasks.size());
        assertEquals("cat", tasks.get(0).word());
    }

    @Test
    void generateTabuTasksDropsCardWhoseForbiddenWordContainsTheTarget() {
        OllamaTabuAI ai = aiReplying(prompt ->
                "[{\"word\": \"cat\", \"forbiddenWords\": [\"cats\", \"pet\", \"tail\", \"fur\", \"paw\"]}]");

        assertThrows(AiException.class, () -> ai.generateTabuTasks(1, Round.Difficulty.EASY));
    }

    @Test
    void generateTabuTasksDeduplicatesForbiddenWordsIgnoringCase() {
        OllamaTabuAI ai = aiReplying(prompt -> """
                [
                  {"word": "cat", "forbiddenWords": ["Meow", "meow", "pet", "tail", "fur", "whiskers"]},
                  {"word": "dog", "forbiddenWords": ["bark", "BARK", "pet", "leash", "paw"]}
                ]
                """);

        List<TabuTaskDTO> tasks = ai.generateTabuTasks(2, Round.Difficulty.EASY);

        assertEquals(1, tasks.size());
        assertEquals(List.of("Meow", "pet", "tail", "fur", "whiskers"), tasks.get(0).forbiddenWords());
    }

    @Test
    void generateTabuTasksAsksAgainOnlyForMissingCards() {
        List<String> prompts = new ArrayList<>();
        OllamaTabuAI ai = aiReplying(prompt -> {
            prompts.add(prompt);
            return prompts.size() == 1
                    ? "[{\"word\": \"cat\", \"forbiddenWords\": [\"meow\", \"pet\", \"tail\", \"whiskers\", \"fur\"]}]"
                    : "[{\"word\": \"dog\", \"forbiddenWords\": [\"bark\", \"pet\", \"leash\", \"paw\", \"bone\"]}]";
        });

        List<TabuTaskDTO> tasks = ai.generateTabuTasks(2, Round.Difficulty.EASY);

        assertEquals(List.of("cat", "dog"), tasks.stream().map(TabuTaskDTO::word).toList());
        assertEquals(2, prompts.size());
        assertTrue(prompts.get(1).contains("Generate exactly 1 cards"));
        assertTrue(prompts.get(1).contains("Do not use these target words again: cat"));
    }

    @Test
    void generateTabuTasksRecoversFromMalformedFirstResponse() {
        List<String> prompts = new ArrayList<>();
        OllamaTabuAI ai = aiReplying(prompt -> {
            prompts.add(prompt);
            return prompts.size() == 1
                    ? "no json here"
                    : "[{\"word\": \"cat\", \"forbiddenWords\": [\"meow\", \"pet\", \"tail\", \"whiskers\", \"fur\"]}]";
        });

        assertEquals(1, ai.generateTabuTasks(1, Round.Difficulty.EASY).size());
        assertEquals(2, prompts.size());
    }

    @Test
    void generateTabuTasksReturnsPartialResultAfterRetriesAreExhausted() {
        List<String> prompts = new ArrayList<>();
        OllamaTabuAI ai = aiReplying(prompt -> {
            prompts.add(prompt);
            return "[{\"word\": \"cat\", \"forbiddenWords\": [\"meow\", \"pet\", \"tail\", \"whiskers\", \"fur\"]}]";
        });

        List<TabuTaskDTO> tasks = ai.generateTabuTasks(3, Round.Difficulty.EASY);

        assertEquals(1, tasks.size());
        assertEquals(3, prompts.size());
    }

    @Test
    void generateTabuTasksNeverReturnsMoreCardsThanRequested() {
        OllamaTabuAI ai = aiReplying(prompt -> """
                [
                  {"word": "cat", "forbiddenWords": ["meow", "pet", "tail", "whiskers", "fur"]},
                  {"word": "dog", "forbiddenWords": ["bark", "pet", "leash", "paw", "bone"]}
                ]
                """);

        assertEquals(1, ai.generateTabuTasks(1, Round.Difficulty.EASY).size());
    }

    @Test
    void generateTabuTasksDeduplicatesRepeatedWords() {
        OllamaTabuAI ai = aiReplying(prompt -> """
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
        OllamaTabuAI ai = aiReplying(prompt -> "[]");

        assertThrows(AiException.class, () -> ai.generateTabuTasks(1, Round.Difficulty.EASY));
    }

    @Test
    void generateTabuTasksWorksForEveryDifficulty() {
        OllamaTabuAI ai = aiReplying(prompt -> """
                [{"word": "x", "forbiddenWords": ["a", "b", "c", "d", "e"]}]
                """);

        for (Round.Difficulty difficulty : Round.Difficulty.values()) {
            assertTrue(ai.generateTabuTasks(1, difficulty).size() == 1);
        }
    }
}
