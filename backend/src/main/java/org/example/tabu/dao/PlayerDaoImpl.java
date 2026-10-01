package org.example.tabu.dao;

import org.example.tabu.connection.DatabaseConnectionFactory;
import org.example.tabu.exception.DaoException;
import org.example.tabu.exception.EntityNotFoundException;
import org.example.tabu.model.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PlayerDaoImpl implements PlayerDao {

    private final DatabaseConnectionFactory connectionFactory;

    public PlayerDaoImpl() {
        this(DatabaseConnectionFactory.getInstance());
    }

    public PlayerDaoImpl(DatabaseConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public Player create(Player player) {
        String sql = "INSERT INTO players (id, name) VALUES (?, ?)";
        UUID id = player.id() != null ? player.id() : UUID.randomUUID();
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());
            statement.setString(2, player.name());
            statement.executeUpdate();
            return new Player(id, player.name());
        } catch (SQLException e) {
            throw new DaoException("Failed to create player", e);
        }
    }

    @Override
    public Optional<Player> findById(UUID id) {
        String sql = "SELECT id, name FROM players WHERE id = ?";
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
            throw new DaoException("Failed to find player by id", e);
        }
    }

    @Override
    public List<Player> findAll() {
        String sql = "SELECT id, name FROM players";
        List<Player> players = new ArrayList<>();
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                players.add(mapRow(rs));
            }
            return players;
        } catch (SQLException e) {
            throw new DaoException("Failed to find all players", e);
        }
    }

    @Override
    public Player update(Player player) {
        String sql = "UPDATE players SET name = ? WHERE id = ?";
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, player.name());
            statement.setString(2, player.id().toString());
            int updated = statement.executeUpdate();
            if (updated == 0) {
                throw new EntityNotFoundException("Player", player.id());
            }
            return player;
        } catch (SQLException e) {
            throw new DaoException("Failed to update player", e);
        }
    }

    @Override
    public void delete(UUID id) {
        String sql = "DELETE FROM players WHERE id = ?";
        try (Connection connection = connectionFactory.createConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());
            int deleted = statement.executeUpdate();
            if (deleted == 0) {
                throw new EntityNotFoundException("Player", id);
            }
        } catch (SQLException e) {
            throw new DaoException("Failed to delete player", e);
        }
    }

    private Player mapRow(ResultSet rs) throws SQLException {
        return new Player(UUID.fromString(rs.getString("id")), rs.getString("name"));
    }
}
