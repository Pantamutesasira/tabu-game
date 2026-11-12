package org.example.tabu.dao;

import org.example.tabu.connection.DatabaseConnectionFactory;
import org.example.tabu.model.TabuWord;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public class TabuWordDaoImpl extends AbstractJdbcDao<TabuWord> implements TabuWordDao {

    /** Shared with the solution-attempt query, which joins tabu words as {@code t}. */
    static final String TABU_WORD_COLUMNS = "t.id AS tabu_word_id, t.word, t.forbidden_words, t.round_index";

    public TabuWordDaoImpl() {
        this(DatabaseConnectionFactory.getInstance());
    }

    public TabuWordDaoImpl(DatabaseConnectionFactory connectionFactory) {
        super(connectionFactory, "TabuWord", "Tabu word references a round that does not exist");
    }

    @Override
    public TabuWord create(TabuWord tabuWord) {
        UUID id = idOrNew(tabuWord.id());
        execute("INSERT INTO tabu_words (id, word, forbidden_words, round_index, round_id) VALUES (?, ?, ?, ?, ?)", s -> {
            s.setString(1, id.toString());
            s.setString(2, tabuWord.word());
            s.setString(3, toJson(tabuWord.forbiddenWords()));
            s.setInt(4, tabuWord.roundIndex());
            s.setString(5, tabuWord.round().id().toString());
        });
        return new TabuWord(id, tabuWord.word(), tabuWord.forbiddenWords(), tabuWord.roundIndex(), tabuWord.round());
    }

    @Override
    public TabuWord update(TabuWord tabuWord) {
        requireUpdated(execute("UPDATE tabu_words SET word = ?, forbidden_words = ?, round_index = ?, round_id = ? WHERE id = ?", s -> {
            s.setString(1, tabuWord.word());
            s.setString(2, toJson(tabuWord.forbiddenWords()));
            s.setInt(3, tabuWord.roundIndex());
            s.setString(4, tabuWord.round().id().toString());
            s.setString(5, tabuWord.id().toString());
        }), tabuWord.id());
        return tabuWord;
    }

    @Override
    public List<TabuWord> findByRoundId(UUID roundId) {
        return queryList(selectBase() + " WHERE t.round_id = ? ORDER BY t.round_index",
                s -> s.setString(1, roundId.toString()));
    }

    @Override
    String selectBase() {
        return "SELECT " + TABU_WORD_COLUMNS + ", " + RoundDaoImpl.ROUND_COLUMNS
                + " FROM tabu_words t JOIN rounds r ON r.id = t.round_id" + RoundDaoImpl.JOIN_ROUND_CREATOR;
    }

    @Override
    String idColumn() {
        return "t.id";
    }

    @Override
    String table() {
        return "tabu_words";
    }

    @Override
    TabuWord mapRow(ResultSet rs) throws SQLException {
        return mapTabuWord(rs);
    }

    /** Maps the {@link #TABU_WORD_COLUMNS} plus the round columns of the current row. */
    static TabuWord mapTabuWord(ResultSet rs) throws SQLException {
        return new TabuWord(UUID.fromString(rs.getString("tabu_word_id")), rs.getString("word"),
                fromJson(rs.getString("forbidden_words")), rs.getInt("round_index"), RoundDaoImpl.mapRound(rs));
    }
}
