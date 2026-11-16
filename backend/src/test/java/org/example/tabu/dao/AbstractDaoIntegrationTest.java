package org.example.tabu.dao;

import org.example.tabu.connection.DatabaseConnectionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.testcontainers.containers.MariaDBContainer;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public abstract class AbstractDaoIntegrationTest {

    /**
     * One MariaDB container for the whole test JVM (singleton pattern). With {@code @Container} every
     * test class started and stopped its own container, which alone exceeded the 2 minute CI limit.
     * Tables are emptied after each test; Testcontainers' Ryuk removes the container when the JVM exits.
     */
    static final MariaDBContainer<?> MARIADB = new MariaDBContainer<>("mariadb:11.8")
            .withDatabaseName("tabu")
            .withUsername("tabu")
            .withPassword("tabu");

    static {
        MARIADB.start();
    }

    @BeforeAll
    static void setUpSchema() throws SQLException, IOException {
        DatabaseConnectionFactory.configureForTests(MARIADB.getJdbcUrl(), MARIADB.getUsername(), MARIADB.getPassword());

        String schema;
        try (InputStream in = AbstractDaoIntegrationTest.class.getClassLoader().getResourceAsStream("schema.sql")) {
            schema = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }

        try (Connection connection = DatabaseConnectionFactory.getInstance().createConnection();
             Statement statement = connection.createStatement()) {
            for (String sqlStatement : schema.split(";")) {
                String trimmed = sqlStatement.trim();
                if (!trimmed.isEmpty()) {
                    statement.execute(trimmed);
                }
            }
        }
    }

    @AfterEach
    void cleanUpTables() throws SQLException {
        try (Connection connection = DatabaseConnectionFactory.getInstance().createConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("SET FOREIGN_KEY_CHECKS = 0");
            statement.execute("TRUNCATE TABLE solution_attempts");
            statement.execute("TRUNCATE TABLE tabu_words");
            statement.execute("TRUNCATE TABLE rounds");
            statement.execute("TRUNCATE TABLE players");
            statement.execute("SET FOREIGN_KEY_CHECKS = 1");
        }
    }
}
