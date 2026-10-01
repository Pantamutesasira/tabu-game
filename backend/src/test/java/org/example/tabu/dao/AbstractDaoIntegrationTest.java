package org.example.tabu.dao;

import org.example.tabu.connection.DatabaseConnectionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

@Testcontainers
public abstract class AbstractDaoIntegrationTest {

    @Container
    static final MariaDBContainer<?> MARIADB = new MariaDBContainer<>("mariadb:11.8")
            .withDatabaseName("tabu")
            .withUsername("tabu")
            .withPassword("tabu");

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
