package org.example.tabu.dao;

import org.example.tabu.connection.DatabaseConnectionFactory;
import org.example.tabu.model.Player;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class PlayerDaoImpl extends AbstractJdbcDao<Player> {

    public PlayerDaoImpl() {
        this(DatabaseConnectionFactory.getInstance());
    }

    public PlayerDaoImpl(DatabaseConnectionFactory connectionFactory) {
        super(connectionFactory, "Player", "A player with this id already exists");
    }

    @Override
    public Player create(Player player) {
        UUID id = idOrNew(player.id());
        execute("INSERT INTO players (id, name) VALUES (?, ?)", s -> {
            s.setString(1, id.toString());
            s.setString(2, player.name());
        });
        return new Player(id, player.name());
    }

    @Override
    public Player update(Player player) {
        requireUpdated(execute("UPDATE players SET name = ? WHERE id = ?", s -> {
            s.setString(1, player.name());
            s.setString(2, player.id().toString());
        }), player.id());
        return player;
    }

    @Override
    String selectBase() {
        return "SELECT id, name FROM players";
    }

    @Override
    String idColumn() {
        return "id";
    }

    @Override
    String table() {
        return "players";
    }

    @Override
    Player mapRow(ResultSet rs) throws SQLException {
        return new Player(UUID.fromString(rs.getString("id")), rs.getString("name"));
    }
}
