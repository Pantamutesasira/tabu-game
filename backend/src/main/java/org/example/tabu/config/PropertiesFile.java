package org.example.tabu.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.function.BiFunction;

/**
 * A {@code .properties} file from the classpath whose problems (missing file, missing or blank key)
 * are reported with the caller's own exception type, e.g. {@code DaoException::new} for
 * {@code db.properties} and {@code AiException::new} for {@code ai.properties}.
 */
public final class PropertiesFile {

    private final Properties properties;
    private final BiFunction<String, Throwable, ? extends RuntimeException> errorFactory;

    PropertiesFile(Properties properties, BiFunction<String, Throwable, ? extends RuntimeException> errorFactory) {
        this.properties = properties;
        this.errorFactory = errorFactory;
    }

    public static PropertiesFile load(String fileName,
                                      BiFunction<String, Throwable, ? extends RuntimeException> errorFactory) {
        Properties properties = new Properties();
        try (InputStream in = PropertiesFile.class.getClassLoader().getResourceAsStream(fileName)) {
            if (in == null) {
                throw errorFactory.apply(fileName + " not found on classpath", null);
            }
            properties.load(in);
        } catch (IOException e) {
            throw errorFactory.apply("Failed to load " + fileName, e);
        }
        return new PropertiesFile(properties, errorFactory);
    }

    /** @return the trimmed-nonblank value of {@code key}; never {@code null} */
    public String require(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw errorFactory.apply("Missing required property: " + key, null);
        }
        return value;
    }
}
