package org.example.tabu.connection;

import org.example.tabu.exception.DaoException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton + Factory: holds the DB connection settings (loaded once from
 * {@code db.properties}) and creates a new JDBC {@link Connection} on demand.
 */
public final class DatabaseConnectionFactory {

    private static final String PROPERTIES_FILE = "db.properties";
    private static volatile DatabaseConnectionFactory instance;

    private final String url;
    private final String user;
    private final String password;

    private DatabaseConnectionFactory() {
        Properties properties = new Properties();
        try (InputStream in = DatabaseConnectionFactory.class.getClassLoader()
                .getResourceAsStream(PROPERTIES_FILE)) {
            if (in == null) {
                throw new DaoException(PROPERTIES_FILE + " not found on classpath", null);
            }
            properties.load(in);
        } catch (IOException e) {
            throw new DaoException("Failed to load " + PROPERTIES_FILE, e);
        }

        this.url = requireProperty(properties, "db.url");
        this.user = requireProperty(properties, "db.user");
        this.password = requireProperty(properties, "db.password");
    }

    private DatabaseConnectionFactory(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private static String requireProperty(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new DaoException("Missing required property: " + key, null);
        }
        return value;
    }

    public static DatabaseConnectionFactory getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnectionFactory.class) {
                if (instance == null) {
                    instance = new DatabaseConnectionFactory();
                }
            }
        }
        return instance;
    }

    /**
     * Test-only hook: points the singleton at an explicit JDBC URL (e.g. a
     * Testcontainers-managed MariaDB instance) instead of {@code db.properties}.
     */
    public static synchronized void configureForTests(String url, String user, String password) {
        instance = new DatabaseConnectionFactory(url, user, password);
    }

    public Connection createConnection() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DaoException("Failed to open database connection", e);
        }
    }
}
