package org.example.tabu.ai;

import org.example.tabu.config.PropertiesFile;
import org.example.tabu.exception.AiException;

/**
 * Ollama connection and sampling settings. Loaded once from {@code ai.properties} and shared as a
 * singleton via {@link #getInstance()}.
 */
public record AiConfig(String baseUrl, String model, double temperature, double topP, int topK) {

    private static final String PROPERTIES_FILE = "ai.properties";
    private static volatile AiConfig instance;

    private static AiConfig fromProperties() {
        PropertiesFile properties = PropertiesFile.load(PROPERTIES_FILE, AiException::new);
        return new AiConfig(
                properties.require("ai.ollama.base-url"),
                properties.require("ai.ollama.model"),
                Double.parseDouble(properties.require("ai.ollama.temperature")),
                Double.parseDouble(properties.require("ai.ollama.top-p")),
                Integer.parseInt(properties.require("ai.ollama.top-k")));
    }

    public static AiConfig getInstance() {
        if (instance == null) {
            synchronized (AiConfig.class) {
                if (instance == null) {
                    instance = fromProperties();
                }
            }
        }
        return instance;
    }

    /** Test-only hook: points the singleton at an explicit Ollama instance instead of {@code ai.properties}. */
    public static synchronized void configureForTests(String baseUrl, String model, double temperature, double topP, int topK) {
        instance = new AiConfig(baseUrl, model, temperature, topP, topK);
    }
}
