package org.example.tabu.ai;

import org.example.tabu.exception.AiException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton: holds the Ollama connection/model settings, loaded once from
 * {@code ai.properties}.
 */
public final class AiConfig {

    private static final String PROPERTIES_FILE = "ai.properties";
    private static volatile AiConfig instance;

    private final String baseUrl;
    private final String model;
    private final double temperature;
    private final double topP;
    private final int topK;

    private AiConfig() {
        Properties properties = new Properties();
        try (InputStream in = AiConfig.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (in == null) {
                throw new AiException(PROPERTIES_FILE + " not found on classpath");
            }
            properties.load(in);
        } catch (IOException e) {
            throw new AiException("Failed to load " + PROPERTIES_FILE, e);
        }

        this.baseUrl = requireProperty(properties, "ai.ollama.base-url");
        this.model = requireProperty(properties, "ai.ollama.model");
        this.temperature = Double.parseDouble(requireProperty(properties, "ai.ollama.temperature"));
        this.topP = Double.parseDouble(requireProperty(properties, "ai.ollama.top-p"));
        this.topK = Integer.parseInt(requireProperty(properties, "ai.ollama.top-k"));
    }

    private AiConfig(String baseUrl, String model, double temperature, double topP, int topK) {
        this.baseUrl = baseUrl;
        this.model = model;
        this.temperature = temperature;
        this.topP = topP;
        this.topK = topK;
    }

    private static String requireProperty(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new AiException("Missing required property: " + key);
        }
        return value;
    }

    public static AiConfig getInstance() {
        if (instance == null) {
            synchronized (AiConfig.class) {
                if (instance == null) {
                    instance = new AiConfig();
                }
            }
        }
        return instance;
    }

    /** Test-only hook: points the singleton at an explicit Ollama instance instead of {@code ai.properties}. */
    public static synchronized void configureForTests(String baseUrl, String model, double temperature, double topP, int topK) {
        instance = new AiConfig(baseUrl, model, temperature, topP, topK);
    }

    public String baseUrl() {
        return baseUrl;
    }

    public String model() {
        return model;
    }

    public double temperature() {
        return temperature;
    }

    public double topP() {
        return topP;
    }

    public int topK() {
        return topK;
    }
}
