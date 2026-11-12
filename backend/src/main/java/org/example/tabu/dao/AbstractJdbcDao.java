package org.example.tabu.dao;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.tabu.connection.DatabaseConnectionFactory;
import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.exception.DaoException;
import org.example.tabu.exception.EntityNotFoundException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Plain-JDBC plumbing shared by every DAO: connection handling, {@code PreparedStatement} binding
 * (so SQL injection is impossible), and the one place where {@link SQLException}s become
 * {@link DaoException}s and constraint violations become {@link BusinessRuleViolationException}s.
 * Subclasses only supply SQL and row mapping.
 */
abstract class AbstractJdbcDao<T> implements Dao<T> {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final TypeReference<List<String>> STRING_LIST = new TypeReference<>() {
    };

    /** Binds the {@code ?} placeholders of a statement. */
    @FunctionalInterface
    interface Binder {
        void bind(PreparedStatement statement) throws SQLException;
    }

    /** Turns a result set into a value. */
    @FunctionalInterface
    interface Extractor<R> {
        R extract(ResultSet resultSet) throws SQLException;
    }

    private final DatabaseConnectionFactory connectionFactory;
    private final String entityName;
    private final String integrityViolationMessage;

    /**
     * @param integrityViolationMessage reported (as a business-rule violation) when a write breaks a
     *                                  foreign-key or unique constraint
     */
    AbstractJdbcDao(DatabaseConnectionFactory connectionFactory, String entityName, String integrityViolationMessage) {
        this.connectionFactory = connectionFactory;
        this.entityName = entityName;
        this.integrityViolationMessage = integrityViolationMessage;
    }

    /** {@code SELECT ... FROM ... [JOIN ...]} without a {@code WHERE} clause. */
    abstract String selectBase();

    /** Primary-key column as it appears in {@link #selectBase()}, e.g. {@code r.id}. */
    abstract String idColumn();

    abstract String table();

    abstract T mapRow(ResultSet resultSet) throws SQLException;

    @Override
    public Optional<T> findById(UUID id) {
        return queryList(selectBase() + " WHERE " + idColumn() + " = ?", s -> s.setString(1, id.toString()))
                .stream().findFirst();
    }

    @Override
    public List<T> findAll() {
        return queryList(selectBase(), s -> {
        });
    }

    @Override
    public void delete(UUID id) {
        requireUpdated(execute("DELETE FROM " + table() + " WHERE id = ?", s -> s.setString(1, id.toString())), id);
    }

    List<T> queryList(String sql, Binder binder) {
        return query(sql, binder, rs -> {
            List<T> rows = new ArrayList<>();
            while (rs.next()) {
                rows.add(mapRow(rs));
            }
            return rows;
        });
    }

    <R> R query(String sql, Binder binder, Extractor<R> extractor) {
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                return extractor.extract(resultSet);
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to read " + entityName, e);
        }
    }

    /** Runs an INSERT/UPDATE/DELETE and returns the number of affected rows. */
    int execute(String sql, Binder binder) {
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            binder.bind(statement);
            return statement.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new BusinessRuleViolationException(integrityViolationMessage, e);
        } catch (SQLException e) {
            throw new DaoException("Failed to write " + entityName, e);
        }
    }

    void requireUpdated(int affectedRows, UUID id) {
        if (affectedRows == 0) {
            throw new EntityNotFoundException(entityName, id);
        }
    }

    static UUID idOrNew(UUID id) {
        return id != null ? id : UUID.randomUUID();
    }

    /** Binds a nullable UUID column. */
    static void setUuid(PreparedStatement statement, int index, UUID id) throws SQLException {
        if (id == null) {
            statement.setNull(index, Types.VARCHAR);
        } else {
            statement.setString(index, id.toString());
        }
    }

    static String toJson(List<String> values) {
        try {
            return JSON.writeValueAsString(values);
        } catch (JsonProcessingException e) {
            throw new DaoException("Failed to serialise list to JSON", e);
        }
    }

    static List<String> fromJson(String json) {
        try {
            return JSON.readValue(json, STRING_LIST);
        } catch (JsonProcessingException e) {
            throw new DaoException("Stored JSON column is not a list of strings", e);
        }
    }
}
