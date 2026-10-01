package org.example.tabu.ai;

import org.example.tabu.exception.AiException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AiConfigTest {

    private static Field instanceField() throws NoSuchFieldException {
        Field field = AiConfig.class.getDeclaredField("instance");
        field.setAccessible(true);
        return field;
    }

    private AiConfig savedInstance;

    @BeforeEach
    void saveInstance() throws Exception {
        savedInstance = (AiConfig) instanceField().get(null);
    }

    @AfterEach
    void restoreInstance() throws Exception {
        instanceField().set(null, savedInstance);
    }

    @Test
    void requirePropertyThrowsOnMissingKey() throws Exception {
        Method method = AiConfig.class.getDeclaredMethod("requireProperty", Properties.class, String.class);
        method.setAccessible(true);
        Properties properties = new Properties();

        InvocationTargetException wrapper = assertThrows(InvocationTargetException.class,
                () -> method.invoke(null, properties, "ai.ollama.model"));
        assertInstanceOf(AiException.class, wrapper.getCause());
    }

    @Test
    void requirePropertyThrowsOnBlankValue() throws Exception {
        Method method = AiConfig.class.getDeclaredMethod("requireProperty", Properties.class, String.class);
        method.setAccessible(true);
        Properties properties = new Properties();
        properties.setProperty("ai.ollama.model", "   ");

        InvocationTargetException wrapper = assertThrows(InvocationTargetException.class,
                () -> method.invoke(null, properties, "ai.ollama.model"));
        assertInstanceOf(AiException.class, wrapper.getCause());
    }

    @Test
    void getInstanceLazilyConstructsFromClasspathProperties() throws Exception {
        instanceField().set(null, null);

        AiConfig config = AiConfig.getInstance();

        assertNotNull(config);
        assertEquals("http://localhost:11434", config.baseUrl());
    }

    @Test
    void getInstanceReturnsCachedInstanceWithoutReconstructing() {
        AiConfig.configureForTests("http://localhost:11434", "llama3.2:1b", 0.7, 0.9, 40);
        AiConfig first = AiConfig.getInstance();

        AiConfig second = AiConfig.getInstance();

        assertSame(first, second);
    }

    @Test
    void configureForTestsOverridesAllSettings() {
        AiConfig.configureForTests("http://example:11434", "test-model", 0.1, 0.2, 10);

        AiConfig config = AiConfig.getInstance();

        assertEquals("http://example:11434", config.baseUrl());
        assertEquals("test-model", config.model());
        assertEquals(0.1, config.temperature());
        assertEquals(0.2, config.topP());
        assertEquals(10, config.topK());
    }
}
