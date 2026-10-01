package org.example.tabu.dao;

import org.example.tabu.connection.DatabaseConnectionFactory;
import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.exception.DaoException;
import org.example.tabu.exception.EntityNotFoundException;
import org.example.tabu.model.Player;
import org.example.tabu.model.Round;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class RoundDaoImpl implements RoundDao {

    private static final String SELECT_BASE =
            "SELECT r.id, r.created_at, r.difficulty, r.active, r.creator_id, p.name AS creator_name "
                    + "FROM rounds r LEFT JOIN players p ON p.id = r.creator_id";

    private final DatabaseConnectionFactory connectionFactory;

    public RoundDaoImpl() {
        this(DatabaseConnectionFactory.getInstance());
    }

    public RoundDaoImpl(DatabaseConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public Round create(Round round) {
        String sql = "INSERT INTO rounds (id, created_at, creator_id, difficulty, active) VALUES (?, ?, ?, ?, ?)";
        UUID id = round.id() != null ? round.id() : UUID.randomUUID();
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());
            statement.setTimestamp(2, Timestamp.valueOf(round.createdAt()));
            if (round.creator() != null) {
                statement.setString(3, round.creator().id().toString());
            } else {
                statement.setNull(3, Types.VARCHAR);
            }
            statement.setString(4, round.difficulty().name());
            statement.setBoolean(5, round.active());
            statement.executeUpdate();
            return new Round(id, round.createdAt(), round.creator(), round.difficulty(), round.active());
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new BusinessRuleViolationException("Round references a creator that does not exist", e);
        } catch (SQLException e) {
            throw new DaoException("Failed to create round", e);
        }
    }

    @Override
    public Optional<Round> findById(UUID id) {
        String sql = SELECT_BASE + " WHERE r.id = ?";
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
            throw new DaoException("Failed to find round by id", e);
        }
    }

    @Override
    public List<Round> findAll() {
        List<Round> rounds = new ArrayList<>();
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BASE);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                rounds.add(mapRow(rs));
            }
            return rounds;
        } catch (SQLException e) {
            throw new DaoException("Failed to find all rounds", e);
        }
    }

    @Override
    public Round update(Round round) {
        String sql = "UPDATE rounds SET created_at = ?, creator_id = ?, difficulty = ?, active = ? WHERE id = ?";
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, Timestamp.valueOf(round.createdAt()));
            if (round.creator() != null) {
                statement.setString(2, round.creator().id().toString());
            } else {
                statement.setNull(2, Types.VARCHAR);
            }
            statement.setString(3, round.difficulty().name());
            statement.setBoolean(4, round.active());
            statement.setString(5, round.id().toString());
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new EntityNotFoundException("Round", round.id());
            }
            return round;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new BusinessRuleViolationException("Round references a creator that does not exist", e);
        } catch (SQLException e) {
            throw new DaoException("Failed to update round", e);
        }
    }

    @Override
    public void delete(UUID id) {
        String sql = "DELETE FROM rounds WHERE id = ?";
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());
            int deleted = statement.executeUpdate();
            if (deleted == 0) {
                throw new EntityNotFoundException("Round", id);
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to delete round", e);
        }
    }

    private Round mapRow(ResultSet rs) throws SQLException {
        UUID id = UUID.fromString(rs.getString("id"));
        String creatorIdStr = rs.getString("creator_id");
        Player creator = null;
        if (creatorIdStr != null) {
            creator = new Player(UUID.fromString(creatorIdStr), rs.getString("creator_name"));
        }
        Round.Difficulty difficulty = Round.Difficulty.valueOf(rs.getString("difficulty"));
        return new Round(id, rs.getTimestamp("created_at").toLocalDateTime(), creator, difficulty, rs.getBoolean("active"));
    }
}
