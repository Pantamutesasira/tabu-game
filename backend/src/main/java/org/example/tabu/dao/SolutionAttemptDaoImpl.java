package org.example.tabu.dao;

import org.example.tabu.connection.DatabaseConnectionFactory;
import org.example.tabu.exception.BusinessRuleViolationException;
import org.example.tabu.model.Player;
import org.example.tabu.model.SolutionAttempt;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SolutionAttemptDaoImpl extends AbstractJdbcDao<SolutionAttempt> implements SolutionAttemptDao {

    public SolutionAttemptDaoImpl() {
        this(DatabaseConnectionFactory.getInstance());
    }

    public SolutionAttemptDaoImpl(DatabaseConnectionFactory connectionFactory) {
        super(connectionFactory, "SolutionAttempt", "Solution attempt references a player or tabu word that does not exist");
    }

    @Override
    public SolutionAttempt create(SolutionAttempt attempt) {
        UUID id = idOrNew(attempt.id());
        UUID playerId = attempt.player().id();
        UUID tabuWordId = attempt.tabuWord().id();

        if (countAttempts(playerId, tabuWordId) >= MAX_ATTEMPTS_PER_TABU_WORD) {
            throw new BusinessRuleViolationException(ATTEMPTS_USED_UP_MESSAGE);
        }

        execute("INSERT INTO solution_attempts (id, solved, submitted_at, prompt, ai_response, player_id, tabu_word_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)", s -> {
            s.setString(1, id.toString());
            s.setBoolean(2, attempt.solved());
            s.setTimestamp(3, Timestamp.valueOf(attempt.submittedAt()));
            s.setString(4, attempt.prompt());
            s.setString(5, attempt.aiResponse());
            s.setString(6, playerId.toString());
            s.setString(7, tabuWordId.toString());
        });
        return new SolutionAttempt(id, attempt.solved(), attempt.submittedAt(), attempt.prompt(),
                attempt.aiResponse(), attempt.player(), attempt.tabuWord());
    }

    @Override
    public SolutionAttempt update(SolutionAttempt attempt) {
        requireUpdated(execute("UPDATE solution_attempts SET solved = ?, ai_response = ? WHERE id = ?", s -> {
            s.setBoolean(1, attempt.solved());
            s.setString(2, attempt.aiResponse());
            s.setString(3, attempt.id().toString());
        }), attempt.id());
        return attempt;
    }

    @Override
    public int countAttempts(UUID playerId, UUID tabuWordId) {
        return query("SELECT COUNT(*) FROM solution_attempts WHERE player_id = ? AND tabu_word_id = ?", s -> {
            s.setString(1, playerId.toString());
            s.setString(2, tabuWordId.toString());
        }, rs -> {
            rs.next();
            return rs.getInt(1);
        });
    }

    @Override
    public List<SolutionAttempt> findByFilter(UUID playerId, UUID roundId) {
        StringBuilder sql = new StringBuilder(selectBase()).append(" WHERE 1=1");
        List<String> params = new ArrayList<>();
        if (playerId != null) {
            sql.append(" AND sa.player_id = ?");
            params.add(playerId.toString());
        }
        if (roundId != null) {
            sql.append(" AND r.id = ?");
            params.add(roundId.toString());
        }
        return queryList(sql.toString(), s -> {
            for (int i = 0; i < params.size(); i++) {
                s.setString(i + 1, params.get(i));
            }
        });
    }

    @Override
    String selectBase() {
        return "SELECT sa.id, sa.solved, sa.submitted_at, sa.prompt, sa.ai_response, sa.player_id, p.name AS player_name, "
                + TabuWordDaoImpl.TABU_WORD_COLUMNS + ", " + RoundDaoImpl.ROUND_COLUMNS
                + " FROM solution_attempts sa"
                + " JOIN players p ON p.id = sa.player_id"
                + " JOIN tabu_words t ON t.id = sa.tabu_word_id"
                + " JOIN rounds r ON r.id = t.round_id"
                + RoundDaoImpl.JOIN_ROUND_CREATOR;
    }

    @Override
    String idColumn() {
        return "sa.id";
    }

    @Override
    String table() {
        return "solution_attempts";
    }

    @Override
    SolutionAttempt mapRow(ResultSet rs) throws SQLException {
        Player player = new Player(UUID.fromString(rs.getString("player_id")), rs.getString("player_name"));
        return new SolutionAttempt(UUID.fromString(rs.getString("id")), rs.getBoolean("solved"),
                rs.getTimestamp("submitted_at").toLocalDateTime(), rs.getString("prompt"),
                rs.getString("ai_response"), player, TabuWordDaoImpl.mapTabuWord(rs));
    }
}
