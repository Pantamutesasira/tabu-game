package org.example.tabu.dao;

import org.example.tabu.connection.DatabaseConnectionFactory;
import org.example.tabu.model.Player;
import org.example.tabu.model.Round;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.UUID;

public class RoundDaoImpl extends AbstractJdbcDao<Round> {

    /**
     * Columns and join needed to materialise a {@link Round} with its (nullable) creator. Shared with
     * the tabu-word and solution-attempt queries, which expose the round under the alias {@code r}.
     */
    static final String ROUND_COLUMNS =
            "r.id AS round_id, r.created_at AS round_created_at, r.difficulty AS round_difficulty, "
                    + "r.active AS round_active, r.creator_id, c.name AS creator_name";
    static final String JOIN_ROUND_CREATOR = " LEFT JOIN players c ON c.id = r.creator_id";

    public RoundDaoImpl() {
        this(DatabaseConnectionFactory.getInstance());
    }

    public RoundDaoImpl(DatabaseConnectionFactory connectionFactory) {
        super(connectionFactory, "Round", "Round references a creator that does not exist");
    }

    @Override
    public Round create(Round round) {
        UUID id = idOrNew(round.id());
        execute("INSERT INTO rounds (id, created_at, creator_id, difficulty, active) VALUES (?, ?, ?, ?, ?)", s -> {
            s.setString(1, id.toString());
            s.setTimestamp(2, Timestamp.valueOf(round.createdAt()));
            setUuid(s, 3, creatorId(round));
            s.setString(4, round.difficulty().name());
            s.setBoolean(5, round.active());
        });
        return new Round(id, round.createdAt(), round.creator(), round.difficulty(), round.active());
    }

    @Override
    public Round update(Round round) {
        requireUpdated(execute("UPDATE rounds SET created_at = ?, creator_id = ?, difficulty = ?, active = ? WHERE id = ?", s -> {
            s.setTimestamp(1, Timestamp.valueOf(round.createdAt()));
            setUuid(s, 2, creatorId(round));
            s.setString(3, round.difficulty().name());
            s.setBoolean(4, round.active());
            s.setString(5, round.id().toString());
        }), round.id());
        return round;
    }

    @Override
    String selectBase() {
        return "SELECT " + ROUND_COLUMNS + " FROM rounds r" + JOIN_ROUND_CREATOR;
    }

    @Override
    String idColumn() {
        return "r.id";
    }

    @Override
    String table() {
        return "rounds";
    }

    @Override
    Round mapRow(ResultSet rs) throws SQLException {
        return mapRound(rs);
    }

    /** Maps the {@link #ROUND_COLUMNS} of the current row. */
    static Round mapRound(ResultSet rs) throws SQLException {
        String creatorId = rs.getString("creator_id");
        Player creator = creatorId == null ? null : new Player(UUID.fromString(creatorId), rs.getString("creator_name"));
        return new Round(UUID.fromString(rs.getString("round_id")),
                rs.getTimestamp("round_created_at").toLocalDateTime(), creator,
                Round.Difficulty.valueOf(rs.getString("round_difficulty")), rs.getBoolean("round_active"));
    }

    private static UUID creatorId(Round round) {
        return round.creator() == null ? null : round.creator().id();
    }
}
