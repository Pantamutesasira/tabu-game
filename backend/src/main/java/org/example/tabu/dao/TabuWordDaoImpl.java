package org.example.tabu.dao;

import org.example.tabu.connection.DatabaseConnectionFactory;
import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.exception.DaoException;
import org.example.tabu.exception.EntityNotFoundException;
import org.example.tabu.model.Player;
import org.example.tabu.model.Round;
import org.example.tabu.model.TabuWord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class TabuWordDaoImpl implements TabuWordDao {

    private static final String SELECT_BASE =
            "SELECT t.id, t.word, t.forbidden_words, t.round_index, t.round_id, "
                    + "r.created_at, r.difficulty, r.active, r.creator_id, p.name AS creator_name "
                    + "FROM tabu_words t "
                    + "JOIN rounds r ON r.id = t.round_id "
                    + "LEFT JOIN players p ON p.id = r.creator_id";

    private final DatabaseConnectionFactory connectionFactory;

    public TabuWordDaoImpl() {
        this(DatabaseConnectionFactory.getInstance());
    }

    public TabuWordDaoImpl(DatabaseConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public TabuWord create(TabuWord tabuWord) {
        String sql = "INSERT INTO tabu_words (id, word, forbidden_words, round_index, round_id) VALUES (?, ?, ?, ?, ?)";
        UUID id = tabuWord.id() != null ? tabuWord.id() : UUID.randomUUID();
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());
            statement.setString(2, tabuWord.word());
            statement.setString(3, toJsonArray(tabuWord.forbiddenWords()));
            statement.setInt(4, tabuWord.roundIndex());
            statement.setString(5, tabuWord.round().id().toString());
            statement.executeUpdate();
            return new TabuWord(id, tabuWord.word(), tabuWord.forbiddenWords(), tabuWord.roundIndex(), tabuWord.round());
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new BusinessRuleViolationException("Tabu word references a round that does not exist", e);
        } catch (SQLException e) {
            throw new DaoException("Failed to create tabu word", e);
        }
    }

    @Override
    public Optional<TabuWord> findById(UUID id) {
        String sql = SELECT_BASE + " WHERE t.id = ?";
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
            throw new DaoException("Failed to find tabu word by id", e);
        }
    }

    @Override
    public List<TabuWord> findAll() {
        List<TabuWord> words = new ArrayList<>();
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BASE);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                words.add(mapRow(rs));
            }
            return words;
        } catch (SQLException e) {
            throw new DaoException("Failed to find all tabu words", e);
        }
    }

    @Override
    public List<TabuWord> findByRoundId(UUID roundId) {
        String sql = SELECT_BASE + " WHERE t.round_id = ? ORDER BY t.round_index";
        List<TabuWord> words = new ArrayList<>();
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, roundId.toString());
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    words.add(mapRow(rs));
                }
            }
            return words;
        } catch (SQLException e) {
            throw new DaoException("Failed to find tabu words by round", e);
        }
    }

    @Override
    public TabuWord update(TabuWord tabuWord) {
        String sql = "UPDATE tabu_words SET word = ?, forbidden_words = ?, round_index = ?, round_id = ? WHERE id = ?";
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tabuWord.word());
            statement.setString(2, toJsonArray(tabuWord.forbiddenWords()));
            statement.setInt(3, tabuWord.roundIndex());
            statement.setString(4, tabuWord.round().id().toString());
            statement.setString(5, tabuWord.id().toString());
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new EntityNotFoundException("TabuWord", tabuWord.id());
            }
            return tabuWord;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new BusinessRuleViolationException("Tabu word references a round that does not exist", e);
        } catch (SQLException e) {
            throw new DaoException("Failed to update tabu word", e);
        }
    }

    @Override
    public void delete(UUID id) {
        String sql = "DELETE FROM tabu_words WHERE id = ?";
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());
            int deleted = statement.executeUpdate();
            if (deleted == 0) {
                throw new EntityNotFoundException("TabuWord", id);
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to delete tabu word", e);
        }
    }

    private TabuWord mapRow(ResultSet rs) throws SQLException {
        UUID id = UUID.fromString(rs.getString("id"));
        UUID roundId = UUID.fromString(rs.getString("round_id"));
        String creatorIdStr = rs.getString("creator_id");
        Player creator = null;
        if (creatorIdStr != null) {
            creator = new Player(UUID.fromString(creatorIdStr), rs.getString("creator_name"));
        }
        Round.Difficulty difficulty = Round.Difficulty.valueOf(rs.getString("difficulty"));
        Round round = new Round(roundId, rs.getTimestamp("created_at").toLocalDateTime(), creator, difficulty, rs.getBoolean("active"));
        List<String> forbiddenWords = parseJsonArray(rs.getString("forbidden_words"));
        return new TabuWord(id, rs.getString("word"), forbiddenWords, rs.getInt("round_index"), round);
    }

    static String toJsonArray(List<String> values) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append('"').append(escapeJson(values.get(i))).append('"');
        }
        return sb.append(']').toString();
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    static List<String> parseJsonArray(String json) {
        List<String> result = new ArrayList<>();
        if (json == null) {
            return result;
        }
        String trimmed = json.trim();
        if (trimmed.length() <= 2) {
            return result;
        }
        String inner = trimmed.substring(1, trimmed.length() - 1);
        StringBuilder current = new StringBuilder();
        boolean escaped = false;
        boolean inQuotes = false;
        for (char c : inner.toCharArray()) {
            if (escaped) {
                current.append(c);
                escaped = false;
                continue;
            }
            if (c == '\\') {
                escaped = true;
            } else if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (!current.isEmpty()) {
            result.add(current.toString());
        }
        return result;
    }
}
