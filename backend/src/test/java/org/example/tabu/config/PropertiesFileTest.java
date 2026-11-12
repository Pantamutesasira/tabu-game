package org.example.tabu.config;

import org.example.tabu.exception.AiException;
import org.example.tabu.exception.DaoException;
import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PropertiesFileTest {

    private static PropertiesFile with(String key, String value) {
        Properties properties = new Properties();
        if (key != null) {
            properties.setProperty(key, value);
        }
        return new PropertiesFile(properties, AiException::new);
    }

    @Test
    void requireReturnsThePresentValue() {
        assertEquals("llama", with("ai.ollama.model", "llama").require("ai.ollama.model"));
    }

    @Test
    void requireThrowsTheCallersExceptionOnMissingKey() {
        PropertiesFile file = with(null, null);

        assertThrows(AiException.class, () -> file.require("ai.ollama.model"));
    }

    @Test
    void requireThrowsTheCallersExceptionOnBlankValue() {
        PropertiesFile file = with("ai.ollama.model", "   ");

        assertThrows(AiException.class, () -> file.require("ai.ollama.model"));
    }

    @Test
    void loadReadsAFileFromTheClasspath() {
        assertEquals("tabu", PropertiesFile.load("db.properties", DaoException::new).require("db.user"));
    }

    @Test
    void loadThrowsTheCallersExceptionWhenTheFileIsMissing() {
        assertThrows(DaoException.class, () -> PropertiesFile.load("does-not-exist.properties", DaoException::new));
    }
}
