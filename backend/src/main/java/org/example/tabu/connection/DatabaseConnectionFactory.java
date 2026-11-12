package org.example.tabu.connection;

import org.example.tabu.config.PropertiesFile;
import org.example.tabu.exception.DaoException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton + Factory: holds the DB connection settings (loaded once from
 * {@code db.properties}) and creates a new JDBC connection on demand.
 */
public final class DatabaseConnectionFactory {

    private static final String PROPERTIES_FILE = "db.properties";
    private static volatile DatabaseConnectionFactory instance;

    private final String url;
    private final String user;
    private final String password;

    private DatabaseConnectionFactory(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private static DatabaseConnectionFactory fromProperties() {
        PropertiesFile properties = PropertiesFile.load(PROPERTIES_FILE, DaoException::new);
        return new DatabaseConnectionFactory(
                properties.require("db.url"), properties.require("db.user"), properties.require("db.password"));
    }

    public static DatabaseConnectionFactory getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnectionFactory.class) {
                if (instance == null) {
                    instance = fromProperties();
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
