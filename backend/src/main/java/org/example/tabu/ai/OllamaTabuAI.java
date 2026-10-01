package org.example.tabu.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import org.example.tabu.exception.AiException;
import org.example.tabu.model.Round;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** {@link TabuAI} implementation backed by a local Ollama model via LangChain4j. */
public class OllamaTabuAI implements TabuAI {

    private static final int FORBIDDEN_WORDS_PER_CARD = 5;

    private static final Map<Round.Difficulty, List<String>> TOPIC_CATEGORIES = Map.of(
            Round.Difficulty.EASY, List.of("everyday objects", "animals", "food", "colors"),
            Round.Difficulty.MIDDLE, List.of("professions", "places", "sports", "activities"),
            Round.Difficulty.HARD, List.of("abstract concepts", "idioms", "technical terms", "historical events")
    );

    private final ModelClient model;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Random random = new Random();

    public OllamaTabuAI() {
        this(toModelClient(buildModel(AiConfig.getInstance())));
    }

    /** Package-visible for tests: lets a fake stand in for the real Ollama-backed model. */
    OllamaTabuAI(ModelClient model) {
        this.model = model;
    }

    /** Thin seam around {@link ChatModel} so tests don't depend on LangChain4j's model types. */
    @FunctionalInterface
    interface ModelClient {
        String chat(String prompt);
    }

    private static ChatModel buildModel(AiConfig config) {
        return OllamaChatModel.builder()
                .baseUrl(config.baseUrl())
                .modelName(config.model())
                .temperature(config.temperature())
                .topP(config.topP())
                .topK(config.topK())
                .timeout(Duration.ofMinutes(2))
                .build();
    }

    private static ModelClient toModelClient(ChatModel model) {
        return model::chat;
    }

    @Override
    public String sendPlayerPrompt(String playerPrompt) {
        try {
            return model.chat(playerPrompt);
        } catch (RuntimeException e) {
            throw new AiException("Failed to get a response from the AI model", e);
        }
    }

    @Override
    public List<TabuTaskDTO> generateTabuTasks(int number, Round.Difficulty difficulty) {
        if (number <= 0) {
            throw new AiException("Number of tabu tasks to generate must be positive, was: " + number);
        }

        String category = pickCategory(difficulty);
        String prompt = buildCardGenerationPrompt(number, difficulty, category);

        String response;
        try {
            response = model.chat(prompt);
        } catch (RuntimeException e) {
            throw new AiException("Failed to generate tabu tasks from the AI model", e);
        }

        return parseTasks(response);
    }

    private String pickCategory(Round.Difficulty difficulty) {
        List<String> categories = TOPIC_CATEGORIES.get(difficulty);
        return categories.get(random.nextInt(categories.size()));
    }

    private String buildCardGenerationPrompt(int number, Round.Difficulty difficulty, String category) {
        return """
                You are generating cards for a Taboo word-guessing game.
                Difficulty: %s. Pick words related to the topic: %s.
                Generate exactly %d cards. Each card has one target word and exactly %d
                forbidden words that may not be used to describe the target word.
                Respond with ONLY a JSON array, no other text, in this exact shape:
                [{"word": "<target>", "forbiddenWords": ["<f1>", "<f2>", "<f3>", "<f4>", "<f5>"]}]
                """.formatted(difficulty, category, number, FORBIDDEN_WORDS_PER_CARD);
    }

    private List<TabuTaskDTO> parseTasks(String response) {
        String json = extractJsonArray(response);
        JsonNode root;
        try {
            root = objectMapper.readTree(json);
        } catch (Exception e) {
            throw new AiException("AI model returned malformed JSON for tabu tasks: " + response, e);
        }

        if (!root.isArray()) {
            throw new AiException("AI model response was not a JSON array: " + response);
        }

        List<TabuTaskDTO> tasks = new ArrayList<>();
        Set<String> seenWords = new LinkedHashSet<>();
        for (JsonNode cardNode : root) {
            TabuTaskDTO task = toTask(cardNode);
            if (seenWords.add(task.word().toLowerCase())) {
                tasks.add(task);
            }
        }

        if (tasks.isEmpty()) {
            throw new AiException("AI model did not return any usable tabu tasks: " + response);
        }
        return tasks;
    }

    private TabuTaskDTO toTask(JsonNode cardNode) {
        JsonNode wordNode = cardNode.get("word");
        JsonNode forbiddenNode = cardNode.get("forbiddenWords");
        if (wordNode == null || wordNode.asText().isBlank() || forbiddenNode == null || !forbiddenNode.isArray()) {
            throw new AiException("AI model returned an incomplete tabu card: " + cardNode);
        }

        List<String> forbiddenWords = new ArrayList<>();
        for (JsonNode forbiddenWord : forbiddenNode) {
            forbiddenWords.add(forbiddenWord.asText());
        }
        if (forbiddenWords.size() != FORBIDDEN_WORDS_PER_CARD) {
            throw new AiException("AI model returned " + forbiddenWords.size()
                    + " forbidden words instead of " + FORBIDDEN_WORDS_PER_CARD + " for card: " + cardNode);
        }

        return new TabuTaskDTO(wordNode.asText(), forbiddenWords);
    }

    private String extractJsonArray(String response) {
        int start = response.indexOf('[');
        int end = response.lastIndexOf(']');
        if (start < 0 || end < start) {
            throw new AiException("AI model response did not contain a JSON array: " + response);
        }
        return response.substring(start, end + 1);
    }
}
