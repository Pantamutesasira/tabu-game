package org.example.tabu.ai;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import org.example.tabu.model.Round;

import java.time.Duration;
import java.util.List;

/**
 * Manual comparison tool, NOT a JUnit test (no {@code @Test} methods, so {@code mvn test} never
 * runs it). Run it directly (e.g. from the IDE, or {@code mvn -q exec:java
 * -Dexec.mainClass=org.example.tabu.ai.ModelBenchmark} with the exec plugin) against a local
 * Ollama that already has every candidate model pulled
 * ({@code ollama pull <model>} for each entry in {@link #CANDIDATE_MODELS}).
 * <p>
 * It times both {@code TabuAI} operations for each candidate and prints the raw output so you can
 * judge quality by eye. Record the results (latency + quality judgement) and the final pick with
 * its justification in the repo's README.md, as required by the sprint 1b brief. The raw output of
 * the runs behind the README comparison is kept in {@code backend/benchmark/ModelBenchMark.txt}.
 */
public final class ModelBenchmark {

    private static final List<String> CANDIDATE_MODELS = List.of(
//            "llama3.2:1b",
//            "llama3.2:3b",
//            "qwen2.5:1.5b"
            "gemma2:2b"
    );

    private static final String SAMPLE_PROMPT = "Describe a small furry pet that says meow, without using the words cat, meow, pet, tail or whiskers.";

    private ModelBenchmark() {
    }

    public static void main(String[] args) {
        String baseUrl = args.length > 0 ? args[0] : "http://localhost:11434";

        for (String modelName : CANDIDATE_MODELS) {
            System.out.println("=== " + modelName + " ===");
            ChatModel model = OllamaChatModel.builder()
                    .baseUrl(baseUrl)
                    .modelName(modelName)
                    .temperature(0.7)
                    .timeout(Duration.ofMinutes(2))
                    .build();
            TabuAI tabuAI = new OllamaTabuAI(model);

            benchmark("sendPlayerPrompt", () -> tabuAI.sendPlayerPrompt(SAMPLE_PROMPT));
            benchmark("generateTabuTasks(EASY)", () -> tabuAI.generateTabuTasks(3, Round.Difficulty.EASY));
            benchmark("generateTabuTasks(HARD)", () -> tabuAI.generateTabuTasks(3, Round.Difficulty.HARD));
            System.out.println();
        }
    }

    private static void benchmark(String label, java.util.function.Supplier<Object> call) {
        long start = System.currentTimeMillis();
        Object result;
        try {
            result = call.get();
        } catch (RuntimeException e) {
            System.out.printf("%-30s FAILED after %dms: %s%n", label, System.currentTimeMillis() - start, e.getMessage());
            return;
        }
        long elapsed = System.currentTimeMillis() - start;
        System.out.printf("%-30s %5dms -> %s%n", label, elapsed, result);
    }
}
