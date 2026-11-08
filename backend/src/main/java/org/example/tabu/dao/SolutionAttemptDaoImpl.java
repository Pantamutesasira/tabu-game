package org.example.tabu.dao;

import org.example.tabu.connection.DatabaseConnectionFactory;
import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.exception.DaoException;
import org.example.tabu.exception.EntityNotFoundException;
import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
import org.example.tabu.model.SolutionAttempt;
import org.example.tabu.model.TabuWord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class SolutionAttemptDaoImpl implements SolutionAttemptDao {

    public static final int MAX_ATTEMPTS_PER_TABU_WORD = 4;

    private static final String SELECT_BASE =
            "SELECT sa.id, sa.solved, sa.submitted_at, sa.prompt, sa.ai_response, "
                    + "sa.player_id, p1.name AS player_name, "
                    + "t.id AS tabu_word_id, t.word, t.forbidden_words, t.round_index, t.round_id, "
                    + "r.created_at AS round_created_at, r.difficulty, r.active, r.creator_id, p2.name AS creator_name "
                    + "FROM solution_attempts sa "
                    + "JOIN players p1 ON p1.id = sa.player_id "
                    + "JOIN tabu_words t ON t.id = sa.tabu_word_id "
                    + "JOIN rounds r ON r.id = t.round_id "
                    + "LEFT JOIN players p2 ON p2.id = r.creator_id";

    private final DatabaseConnectionFactory connectionFactory;

    public SolutionAttemptDaoImpl() {
        this(DatabaseConnectionFactory.getInstance());
    }

    public SolutionAttemptDaoImpl(DatabaseConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public SolutionAttempt create(SolutionAttempt attempt) {
        UUID id = attempt.id() != null ? attempt.id() : UUID.randomUUID();
        UUID playerId = attempt.player().id();
        UUID tabuWordId = attempt.tabuWord().id();

        try (Connection connection = connectionFactory.createConnection()) {
            int existingAttempts = countAttempts(connection, playerId, tabuWordId);
            if (existingAttempts >= MAX_ATTEMPTS_PER_TABU_WORD) {
                throw new BusinessRuleViolationException(
                        "Player " + playerId + " already submitted " + MAX_ATTEMPTS_PER_TABU_WORD
                                + " attempts for tabu word " + tabuWordId);
            }

            String sql = "INSERT INTO solution_attempts (id, solved, submitted_at, prompt, ai_response, player_id, tabu_word_id) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, id.toString());
                statement.setBoolean(2, attempt.solved());
                statement.setTimestamp(3, Timestamp.valueOf(attempt.submittedAt()));
                statement.setString(4, attempt.prompt());
                statement.setString(5, attempt.aiResponse());
                statement.setString(6, playerId.toString());
                statement.setString(7, tabuWordId.toString());
                statement.executeUpdate();
            }
            return new SolutionAttempt(id, attempt.solved(), attempt.submittedAt(), attempt.prompt(),
                    attempt.aiResponse(), attempt.player(), attempt.tabuWord());
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new BusinessRuleViolationException("Solution attempt references a player or tabu word that does not exist", e);
        } catch (SQLException e) {
            throw new DaoException("Failed to create solution attempt", e);
        }
    }

    @Override
    public int countAttempts(UUID playerId, UUID tabuWordId) {
        try (Connection connection = connectionFactory.createConnection()) {
            return countAttempts(connection, playerId, tabuWordId);
        } catch (SQLException e) {
            throw new DaoException("Failed to count solution attempts", e);
        }
    }

    @Override
    public List<SolutionAttempt> findByFilter(UUID playerId, UUID roundId) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1=1");
        List<String> params = new ArrayList<>();
        if (playerId != null) {
            sql.append(" AND sa.player_id = ?");
            params.add(playerId.toString());
        }
        if (roundId != null) {
            sql.append(" AND r.id = ?");
            params.add(roundId.toString());
        }

        List<SolutionAttempt> attempts = new ArrayList<>();
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                statement.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    attempts.add(mapRow(rs));
                }
            }
            return attempts;
        } catch (SQLException e) {
            throw new DaoException("Failed to find solution attempts by filter", e);
        }
    }

    private int countAttempts(Connection connection, UUID playerId, UUID tabuWordId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM solution_attempts WHERE player_id = ? AND tabu_word_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, playerId.toString());
            statement.setString(2, tabuWordId.toString());
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    @Override
    public Optional<SolutionAttempt> findById(UUID id) {
        String sql = SELECT_BASE + " WHERE sa.id = ?";
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to find solution attempt by id", e);
        }
    }

    @Override
    public List<SolutionAttempt> findAll() {
        List<SolutionAttempt> attempts = new ArrayList<>();
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BASE);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                attempts.add(mapRow(rs));
            }
            return attempts;
        } catch (SQLException e) {
            throw new DaoException("Failed to find all solution attempts", e);
        }
    }

    @Override
    public SolutionAttempt update(SolutionAttempt attempt) {
        String sql = "UPDATE solution_attempts SET solved = ?, ai_response = ? WHERE id = ?";
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, attempt.solved());
            statement.setString(2, attempt.aiResponse());
            statement.setString(3, attempt.id().toString());
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new EntityNotFoundException("SolutionAttempt", attempt.id());
            }
            return attempt;
        } catch (SQLException e) {
            throw new DaoException("Failed to update solution attempt", e);
        }
    }

    @Override
    public void delete(UUID id) {
        String sql = "DELETE FROM solution_attempts WHERE id = ?";
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());
            int deleted = statement.executeUpdate();
            if (deleted == 0) {
                throw new EntityNotFoundException("SolutionAttempt", id);
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to delete solution attempt", e);
        }
    }

    private SolutionAttempt mapRow(ResultSet rs) throws SQLException {
        UUID id = UUID.fromString(rs.getString("id"));
        Player player = new Player(UUID.fromString(rs.getString("player_id")), rs.getString("player_name"));

        String creatorIdStr = rs.getString("creator_id");
        Player creator = null;
        if (creatorIdStr != null) {
            creator = new Player(UUID.fromString(creatorIdStr), rs.getString("creator_name"));
        }
        Round.Difficulty difficulty = Round.Difficulty.valueOf(rs.getString("difficulty"));
        Round round = new Round(UUID.fromString(rs.getString("round_id")),
                rs.getTimestamp("round_created_at").toLocalDateTime(), creator, difficulty, rs.getBoolean("active"));

        List<String> forbiddenWords = TabuWordDaoImpl.parseJsonArray(rs.getString("forbidden_words"));
        TabuWord tabuWord = new TabuWord(UUID.fromString(rs.getString("tabu_word_id")), rs.getString("word"),
                forbiddenWords, rs.getInt("round_index"), round);

        return new SolutionAttempt(id, rs.getBoolean("solved"), rs.getTimestamp("submitted_at").toLocalDateTime(),
                rs.getString("prompt"), rs.getString("ai_response"), player, tabuWord);
    }
}
